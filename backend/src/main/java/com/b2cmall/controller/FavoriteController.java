package com.b2cmall.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.b2cmall.common.PageResult;
import com.b2cmall.common.Result;
import com.b2cmall.entity.Favorite;
import com.b2cmall.entity.Product;
import com.b2cmall.mapper.FavoriteMapper;
import com.b2cmall.mapper.ProductMapper;
import com.b2cmall.security.JwtUtils;
import com.b2cmall.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;
    private final JwtUtils jwtUtils;

    @GetMapping("/list")
    public Result<PageResult<ProductVO>> list(@RequestHeader("Authorization") String authHeader,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        Page<Favorite> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Favorite> w = new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime);
        Page<Favorite> result = favoriteMapper.selectPage(page, w);
        List<ProductVO> records = result.getRecords().stream().map(f -> {
            Product p = productMapper.selectById(f.getProductId());
            return p != null ? BeanUtil.copyProperties(p, ProductVO.class) : null;
        }).filter(v -> v != null).toList();
        return Result.success(PageResult.of(result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), records));
    }

    @PostMapping("/toggle")
    public Result<Map<String,Boolean>> toggle(@RequestHeader("Authorization") String authHeader, @RequestBody Map<String,Long> body) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        Long productId = body.get("productId");
        Favorite existing = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
        if (existing != null) { favoriteMapper.deleteById(existing.getId()); return Result.success(Map.of("favorited", false)); }
        Favorite f = new Favorite(); f.setUserId(userId); f.setProductId(productId);
        favoriteMapper.insert(f);
        return Result.success(Map.of("favorited", true));
    }

    @GetMapping("/check/{productId}")
    public Result<Map<String,Boolean>> check(@RequestHeader("Authorization") String authHeader, @PathVariable Long productId) {
        Long userId = jwtUtils.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
        return Result.success(Map.of("favorited", count > 0));
    }
}
