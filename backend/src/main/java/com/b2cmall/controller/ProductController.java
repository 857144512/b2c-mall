package com.b2cmall.controller;

import com.b2cmall.common.PageResult;
import com.b2cmall.common.Result;
import com.b2cmall.dto.ProductQueryDTO;
import com.b2cmall.service.ProductService;
import com.b2cmall.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    public Result<PageResult<ProductVO>> list(ProductQueryDTO dto) {
        log.info("查询商品列表: keyword={}, categoryId={}", dto.getKeyword(), dto.getCategoryId());
        PageResult<ProductVO> page = productService.list(dto);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<ProductVO> detail(@PathVariable Long id) {
        log.info("查询商品详情: id={}", id);
        ProductVO vo = productService.detail(id);
        return Result.success(vo);
    }
}
