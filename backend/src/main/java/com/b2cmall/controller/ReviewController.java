package com.b2cmall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.b2cmall.common.Result;
import com.b2cmall.entity.Order;
import com.b2cmall.entity.OrderItem;
import com.b2cmall.entity.Review;
import com.b2cmall.entity.User;
import com.b2cmall.mapper.OrderItemMapper;
import com.b2cmall.mapper.OrderMapper;
import com.b2cmall.mapper.ReviewMapper;
import com.b2cmall.mapper.UserMapper;
import com.b2cmall.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;

    @GetMapping("/product/{productId}")
    public Result<List<Review>> listByProduct(@PathVariable Long productId) {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getProductId, productId)
                        .orderByDesc(Review::getCreateTime));
        return Result.success(reviews);
    }

    @PostMapping
    public Result<Review> create(@RequestHeader("Authorization") String authHeader,
                                  @RequestBody Map<String, Object> body) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);

        Long productId = ((Number) body.get("productId")).longValue();
        int rating = ((Number) body.get("rating")).intValue();
        String content = (String) body.getOrDefault("content", "");

        // 检查是否已购买该商品
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId));
        boolean bought = false;
        for (Order order : orders) {
            long count = orderItemMapper.selectCount(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderId, order.getId())
                            .eq(OrderItem::getProductId, productId));
            if (count > 0) { bought = true; break; }
        }
        if (!bought) throw new RuntimeException("购买后才能评价");

        Review review = new Review();
        review.setProductId(productId);
        review.setUserId(userId);
        review.setUsername(user.getNickname());
        review.setRating(rating);
        review.setContent(content);
        reviewMapper.insert(review);
        return Result.success(review);
    }
}
