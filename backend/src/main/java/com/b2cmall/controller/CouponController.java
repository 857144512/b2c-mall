package com.b2cmall.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.b2cmall.common.Result;
import com.b2cmall.entity.*;
import com.b2cmall.mapper.*;
import com.b2cmall.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {
    private final com.b2cmall.mapper.CouponMapper couponMapper;
    private final com.b2cmall.mapper.UserCouponMapper userCouponMapper;
    private final JwtUtils jwtUtils;

    @GetMapping("/available")
    public Result<List<Map<String,Object>>> available(@RequestHeader("Authorization") String authHeader) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        List<Coupon> all = couponMapper.selectList(new LambdaQueryWrapper<Coupon>().eq(Coupon::getStatus, 1));
        List<Long> claimed = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId))
                .stream().map(UserCoupon::getCouponId).toList();
        List<Map<String,Object>> result = all.stream().map(c -> {
            Map<String,Object> m = BeanUtil.beanToMap(c);
            m.put("claimed", claimed.contains(c.getId()));
            return m;
        }).collect(Collectors.toList());
        return Result.success(result);
    }

    @PostMapping("/claim/{id}")
    @Transactional
    public Result<Void> claim(@RequestHeader("Authorization") String authHeader, @PathVariable Long id) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        long count = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId).eq(UserCoupon::getCouponId, id));
        if (count > 0) throw new RuntimeException("已领取");
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null || coupon.getUsedCount() >= coupon.getTotalCount()) throw new RuntimeException("已领完");
        UserCoupon uc = new UserCoupon(); uc.setUserId(userId); uc.setCouponId(id);
        userCouponMapper.insert(uc);
        coupon.setUsedCount(coupon.getUsedCount() + 1); couponMapper.updateById(coupon);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<List<Map<String,Object>>> myCoupons(@RequestHeader("Authorization") String authHeader) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        List<UserCoupon> ucs = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId).eq(UserCoupon::getUsed, 0));
        List<Map<String,Object>> result = ucs.stream().map(uc -> {
            Coupon c = couponMapper.selectById(uc.getCouponId());
            Map<String,Object> m = c != null ? BeanUtil.beanToMap(c) : Map.of();
            m.put("userCouponId", uc.getId());
            return m;
        }).collect(Collectors.toList());
        return Result.success(result);
    }
}
