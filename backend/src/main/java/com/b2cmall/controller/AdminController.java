package com.b2cmall.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.b2cmall.common.PageResult;
import com.b2cmall.common.Result;
import com.b2cmall.entity.*;
import com.b2cmall.mapper.*;
import com.b2cmall.vo.OrderVO;
import com.b2cmall.vo.ProductVO;
import com.b2cmall.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    // ===== 仪表盘统计 =====
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> map = new LinkedHashMap<>();
        // 商品总数
        map.put("productCount", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getDeleted, 0)));
        // 用户总数
        map.put("userCount", userMapper.selectCount(null));
        // 订单总数
        map.put("orderCount", orderMapper.selectCount(null));
        // 营收（已支付+已发货+已完成）
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().in(Order::getStatus, List.of(1, 2, 3)));
        BigDecimal revenue = paidOrders.stream()
                .map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        map.put("revenue", revenue);
        // 待处理订单
        map.put("pendingOrders", orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 1)));
        // 各分类商品数量
        List<Map<String, Object>> catStats = categoryMapper.selectList(null).stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", c.getName());
            m.put("count", productMapper.selectCount(
                    new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, c.getId()).eq(Product::getDeleted, 0)));
            return m;
        }).toList();
        map.put("categoryStats", catStats);
        return Result.success(map);
    }

    // ===== 用户管理 =====
    @GetMapping("/users")
    public Result<PageResult<UserVO>> listUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = userMapper.selectPage(page, null);
        List<UserVO> records = result.getRecords().stream().map(u -> {
            UserVO vo = BeanUtil.copyProperties(u, UserVO.class);
            return vo;
        }).toList();
        return Result.success(PageResult.of(result.getTotal(), result.getPages(),
                result.getCurrent(), result.getSize(), records));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setStatus(body.getOrDefault("status", 1));
            userMapper.updateById(user);
        }
        return Result.success();
    }

    // ===== 分类管理 =====
    @GetMapping("/categories")
    public Result<List<Category>> listCategories() {
        return Result.success(categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)));
    }

    @PostMapping("/categories")
    public Result<Category> addCategory(@RequestBody Category category) {
        categoryMapper.insert(category);
        return Result.success(category);
    }

    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success();
    }

    // ===== 订单管理 =====
    @GetMapping("/orders")
    public Result<PageResult<OrderVO>> listOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(page, wrapper);
        List<OrderVO> records = result.getRecords().stream().map(order -> buildOrderVO(order)).toList();
        return Result.success(PageResult.of(result.getTotal(), result.getPages(),
                result.getCurrent(), result.getSize(), records));
    }

    @PostMapping("/orders/{id}/ship")
    public Result<Void> shipOrder(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1) throw new RuntimeException("订单状态不允许发货");
        order.setStatus(2);
        orderMapper.updateById(order);
        return Result.success();
    }

    // ===== 商品管理 =====
    @PostMapping("/products")
    public Result<ProductVO> addProduct(@RequestBody Product product) {
        product.setStatus(1);
        productMapper.insert(product);
        ProductVO vo = new ProductVO();
        vo.setId(product.getId()); vo.setName(product.getName());
        vo.setPrice(product.getPrice()); vo.setStock(product.getStock());
        vo.setCategoryId(product.getCategoryId());
        return Result.success(vo);
    }

    @PutMapping("/products/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productMapper.updateById(product);
        return Result.success();
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productMapper.deleteById(id);
        return Result.success();
    }

    private OrderVO buildOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId()); vo.setOrderNo(order.getOrderNo());
        vo.setTotalAmount(order.getTotalAmount()); vo.setStatus(order.getStatus());
        vo.setStatusDesc(getStatusDesc(order.getStatus()));
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        vo.setCreateTime(order.getCreateTime());
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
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
