package com.b2cmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.b2cmall.common.PageResult;
import com.b2cmall.common.ResultCode;
import com.b2cmall.dto.OrderCreateDTO;
import com.b2cmall.entity.Order;
import com.b2cmall.entity.OrderItem;
import com.b2cmall.entity.Product;
import com.b2cmall.mapper.OrderItemMapper;
import com.b2cmall.mapper.OrderMapper;
import com.b2cmall.mapper.ProductMapper;
import com.b2cmall.service.OrderService;
import com.b2cmall.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final Snowflake snowflake = IdUtil.getSnowflake(1, 1);

    @Override
    @Transactional
    public OrderVO create(Long userId, OrderCreateDTO dto) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderCreateDTO.OrderItemDTO item : dto.getItems()) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) throw new RuntimeException("商品不存在");
            if (product.getStock() < item.getQuantity())
                throw new RuntimeException(ResultCode.STOCK_INSUFFICIENT.getMsg());

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImage());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalPrice());
            product.setStock(product.getStock() - item.getQuantity());
            productMapper.updateById(product);
        }

        Order order = new Order();
        order.setOrderNo(String.valueOf(snowflake.nextId()));
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }
        return buildVO(order, orderItems);
    }

    @Override
    public OrderVO detail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException(ResultCode.ORDER_NOT_FOUND.getMsg());
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        return buildVO(order, items);
    }

    @Override
    public PageResult<OrderVO> listByUser(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> result = orderMapper.selectPage(page, wrapper);
        List<OrderVO> records = result.getRecords().stream().map(order -> {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            return buildVO(order, items);
        }).toList();

        return PageResult.of(result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    @Transactional
    public void pay(Long userId, Long orderId) {
        Order order = getOwnOrder(userId, orderId);
        if (order.getStatus() != 0) throw new RuntimeException("订单状态不允许支付");
        order.setStatus(1);
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order order = getOwnOrder(userId, orderId);
        if (order.getStatus() != 0) throw new RuntimeException(ResultCode.ORDER_STATUS_INVALID.getMsg());
        order.setStatus(4);
        orderMapper.updateById(order);
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                productMapper.updateById(product);
            }
        }
    }

    @Override
    @Transactional
    public void confirm(Long userId, Long orderId) {
        Order order = getOwnOrder(userId, orderId);
        if (order.getStatus() != 2) throw new RuntimeException("仅已发货的订单可以确认收货");
        order.setStatus(3);
        orderMapper.updateById(order);
    }

    private Order getOwnOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException(ResultCode.ORDER_NOT_FOUND.getMsg());
        if (!order.getUserId().equals(userId)) throw new RuntimeException(ResultCode.FORBIDDEN.getMsg());
        return order;
    }

    private OrderVO buildVO(Order order, List<OrderItem> items) {
        OrderVO vo = BeanUtil.copyProperties(order, OrderVO.class);
        vo.setStatusDesc(getStatusDesc(order.getStatus()));
        vo.setItems(BeanUtil.copyToList(items, OrderVO.OrderItemVO.class));
        return vo;
    }

    private String getStatusDesc(Integer status) {
        return switch (status) {
            case 0 -> "待支付"; case 1 -> "已支付"; case 2 -> "已发货";
            case 3 -> "已完成"; case 4 -> "已取消"; default -> "未知";
        };
    }
}
