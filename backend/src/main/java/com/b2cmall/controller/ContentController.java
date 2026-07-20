package com.b2cmall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.b2cmall.common.Result;
import com.b2cmall.entity.Banner;
import com.b2cmall.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/content")
@RequiredArgsConstructor
public class ContentController {
    private final BannerMapper bannerMapper;

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.success(bannerMapper.selectList(
            new LambdaQueryWrapper<Banner>().eq(Banner::getStatus, 1).orderByAsc(Banner::getSortOrder)));
    }

    @GetMapping("/admin/banners")
    public Result<List<Banner>> adminBanners() {
        return Result.success(bannerMapper.selectList(
            new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSortOrder)));
    }

    @PostMapping("/admin/banners")
    public Result<Banner> saveBanner(@RequestBody Banner banner) {
        if (banner.getId() != null) bannerMapper.updateById(banner);
        else bannerMapper.insert(banner);
        return Result.success(banner);
    }

    @DeleteMapping("/admin/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.success();
    }
}
