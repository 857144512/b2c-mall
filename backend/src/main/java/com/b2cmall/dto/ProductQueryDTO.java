package com.b2cmall.dto;

import lombok.Data;

@Data
public class ProductQueryDTO {

    private String keyword;

    private Long categoryId;

    private Integer pageNum = 1;

    private Integer pageSize = 20;
}
