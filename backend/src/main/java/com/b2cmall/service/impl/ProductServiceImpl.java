package com.b2cmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.b2cmall.common.PageResult;
import com.b2cmall.dto.ProductQueryDTO;
import com.b2cmall.entity.Category;
import com.b2cmall.entity.Product;
import com.b2cmall.mapper.CategoryMapper;
import com.b2cmall.mapper.ProductMapper;
import com.b2cmall.service.ProductService;
import com.b2cmall.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResult<ProductVO> list(ProductQueryDTO dto) {
        Page<Product> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(dto.getKeyword()), Product::getName, dto.getKeyword())
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getCreateTime);

        // 分类过滤：父分类自动展开到所有子分类
        if (dto.getCategoryId() != null) {
            List<Long> catIds = new ArrayList<>();
            catIds.add(dto.getCategoryId());
            List<Category> children = categoryMapper.selectList(
                    new LambdaQueryWrapper<Category>().eq(Category::getParentId, dto.getCategoryId()));
            children.forEach(c -> catIds.add(c.getId()));
            wrapper.in(Product::getCategoryId, catIds);
        }

        Page<Product> result = productMapper.selectPage(page, wrapper);

        List<Long> categoryIds = result.getRecords().stream()
                .map(Product::getCategoryId)
                .distinct()
                .toList();
        Map<Long, String> categoryNameMap = categoryIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                        .collect(Collectors.toMap(Category::getId, Category::getName));

        List<ProductVO> records = result.getRecords().stream().map(p -> {
            ProductVO vo = BeanUtil.copyProperties(p, ProductVO.class);
            vo.setCategoryName(categoryNameMap.get(p.getCategoryId()));
            return vo;
        }).toList();

        return PageResult.of(result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public ProductVO detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        ProductVO vo = BeanUtil.copyProperties(product, ProductVO.class);
        Category category = categoryMapper.selectById(product.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        return vo;
    }
}
