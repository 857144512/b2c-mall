package com.b2cmall.service;

import com.b2cmall.common.PageResult;
import com.b2cmall.dto.ProductQueryDTO;
import com.b2cmall.vo.ProductVO;

public interface ProductService {

    PageResult<ProductVO> list(ProductQueryDTO dto);

    ProductVO detail(Long id);
}
