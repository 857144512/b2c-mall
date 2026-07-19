package com.b2cmall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.b2cmall.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
