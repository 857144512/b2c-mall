package com.b2cmall.controller;

import com.b2cmall.common.Result;
import com.b2cmall.entity.Brand;
import com.b2cmall.mapper.BrandMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/brands")
@RequiredArgsConstructor
public class AdminBrandController {
    private final BrandMapper brandMapper;

    @PostMapping
    public Result<Brand> add(@RequestBody Brand b) { brandMapper.insert(b); return Result.success(b); }
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Brand b) { b.setId(id); brandMapper.updateById(b); return Result.success(); }
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { brandMapper.deleteById(id); return Result.success(); }
}
