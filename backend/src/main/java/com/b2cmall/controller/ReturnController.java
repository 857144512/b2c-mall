package com.b2cmall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.b2cmall.common.Result;
import com.b2cmall.entity.ReturnApply;
import com.b2cmall.mapper.ReturnApplyMapper;
import com.b2cmall.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/return")
@RequiredArgsConstructor
public class ReturnController {
    private final ReturnApplyMapper returnApplyMapper;
    private final JwtUtils jwtUtils;

    @PostMapping
    public Result<ReturnApply> create(@RequestHeader("Authorization") String authHeader, @RequestBody Map<String,Object> body) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        ReturnApply ra = new ReturnApply();
        ra.setUserId(userId);
        ra.setOrderId(((Number)body.get("orderId")).longValue());
        ra.setReason((String)body.get("reason"));
        ra.setStatus(0);
        returnApplyMapper.insert(ra);
        return Result.success(ra);
    }

    @GetMapping("/my")
    public Result<List<ReturnApply>> myReturns(@RequestHeader("Authorization") String authHeader) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        return Result.success(returnApplyMapper.selectList(
            new LambdaQueryWrapper<ReturnApply>().eq(ReturnApply::getUserId, userId).orderByDesc(ReturnApply::getCreateTime)));
    }

    @GetMapping("/admin")
    public Result<List<ReturnApply>> adminReturns() {
        return Result.success(returnApplyMapper.selectList(
            new LambdaQueryWrapper<ReturnApply>().orderByDesc(ReturnApply::getCreateTime)));
    }

    @PutMapping("/admin/{id}")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String,Integer> body) {
        ReturnApply ra = returnApplyMapper.selectById(id);
        if (ra != null) { ra.setStatus(body.getOrDefault("status", 1)); returnApplyMapper.updateById(ra); }
        return Result.success();
    }
}
