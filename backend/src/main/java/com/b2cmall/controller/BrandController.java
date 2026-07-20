package com.b2cmall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.b2cmall.common.Result;
import com.b2cmall.entity.Brand;
import com.b2cmall.mapper.BrandMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/brand")
@RequiredArgsConstructor
public class BrandController {
    private final BrandMapper brandMapper;

    @GetMapping("/list")
    public Result<List<Brand>> list() {
        return Result.success(brandMapper.selectList(
            new LambdaQueryWrapper<Brand>().eq(Brand::getStatus, 1).orderByAsc(Brand::getSortOrder)));
    }

    @GetMapping("/all")
    public Result<List<Brand>> all() {
        return Result.success(brandMapper.selectList(
            new LambdaQueryWrapper<Brand>().orderByAsc(Brand::getSortOrder)));
    }
}
