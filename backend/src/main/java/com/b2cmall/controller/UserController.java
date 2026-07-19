package com.b2cmall.controller;

import com.b2cmall.common.Result;
import com.b2cmall.dto.UserLoginDTO;
import com.b2cmall.dto.UserRegisterDTO;
import com.b2cmall.security.JwtUtils;
import com.b2cmall.service.UserService;
import com.b2cmall.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("用户登录: {}", dto.getUsername());
        UserVO vo = userService.login(dto);
        return Result.success(vo);
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody UserRegisterDTO dto) {
        log.info("用户注册: {}", dto.getUsername());
        UserVO vo = userService.register(dto);
        return Result.success(vo);
    }

    @GetMapping("/current")
    public Result<UserVO> current(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        UserVO vo = userService.getCurrentUser(userId);
        return Result.success(vo);
    }
}
