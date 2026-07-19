package com.b2cmall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.b2cmall.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
