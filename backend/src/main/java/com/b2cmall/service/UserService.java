package com.b2cmall.service;

import com.b2cmall.dto.UserLoginDTO;
import com.b2cmall.dto.UserRegisterDTO;
import com.b2cmall.vo.UserVO;

public interface UserService {

    UserVO login(UserLoginDTO dto);

    UserVO register(UserRegisterDTO dto);

    UserVO getCurrentUser(Long userId);
}
