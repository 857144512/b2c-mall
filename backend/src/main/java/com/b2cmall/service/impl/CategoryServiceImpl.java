package com.b2cmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.b2cmall.entity.Category;
import com.b2cmall.mapper.CategoryMapper;
import com.b2cmall.service.CategoryService;
import com.b2cmall.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryVO> listTree() {
        List<Category> categories = categoryMapper.selectList(null);
        List<CategoryVO> voList = categories.stream()
                .map(c -> BeanUtil.copyProperties(c, CategoryVO.class))
                .sorted(Comparator.comparing(CategoryVO::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        Map<Long, List<CategoryVO>> parentMap = voList.stream()
                .filter(v -> v.getParentId() != null && v.getParentId() != 0)
                .collect(Collectors.groupingBy(CategoryVO::getParentId));

        List<CategoryVO> roots = new ArrayList<>();
        for (CategoryVO vo : voList) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0) {
                roots.add(vo);
            }
        }

        for (CategoryVO root : roots) {
            root.setChildren(parentMap.getOrDefault(root.getId(), List.of()));
        }

        return roots;
    }
}
