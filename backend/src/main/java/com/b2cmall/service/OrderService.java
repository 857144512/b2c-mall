package com.b2cmall.service;

import com.b2cmall.common.PageResult;
import com.b2cmall.dto.OrderCreateDTO;
import com.b2cmall.vo.OrderVO;

public interface OrderService {
    OrderVO create(Long userId, OrderCreateDTO dto);
    OrderVO detail(Long orderId);
    PageResult<OrderVO> listByUser(Long userId, Integer pageNum, Integer pageSize, Integer status);
    void pay(Long userId, Long orderId);
    void cancel(Long userId, Long orderId);
    void confirm(Long userId, Long orderId);
}
