package com.b2cmall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {

    @NotEmpty(message = "订单项不能为空")
    private List<OrderItemDTO> items;

    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    private String receiverAddress;

    private String remark;

    @Data
    public static class OrderItemDTO {
        private Long productId;
        private Integer quantity;
    }
}
