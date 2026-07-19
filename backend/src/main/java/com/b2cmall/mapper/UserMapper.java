package com.b2cmall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.b2cmall.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
