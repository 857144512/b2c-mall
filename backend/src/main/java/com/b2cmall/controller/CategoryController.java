package com.b2cmall.controller;

import com.b2cmall.common.Result;
import com.b2cmall.service.CategoryService;
import com.b2cmall.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<CategoryVO>> tree() {
        log.info("查询分类树");
        List<CategoryVO> tree = categoryService.listTree();
        return Result.success(tree);
    }
}
