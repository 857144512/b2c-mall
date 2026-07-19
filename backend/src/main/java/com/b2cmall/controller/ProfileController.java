package com.b2cmall.controller;

import cn.hutool.core.bean.BeanUtil;
import com.b2cmall.common.Result;
import com.b2cmall.entity.User;
import com.b2cmall.mapper.UserMapper;
import com.b2cmall.security.JwtUtils;
import com.b2cmall.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    @PutMapping
    public Result<UserVO> updateProfile(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody Map<String, String> body) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        if (body.containsKey("nickname")) user.setNickname(body.get("nickname"));
        if (body.containsKey("phone")) user.setPhone(body.get("phone"));
        if (body.containsKey("email")) user.setEmail(body.get("email"));
        if (body.containsKey("avatar")) user.setAvatar(body.get("avatar"));
        if (body.containsKey("password") && !body.get("password").isBlank()) {
            user.setPassword(passwordEncoder.encode(body.get("password")));
        }
        userMapper.updateById(user);

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setToken(null);
        return Result.success(vo);
    }
}
