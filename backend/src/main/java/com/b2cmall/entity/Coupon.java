package com.b2cmall.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data @TableName("t_coupon")
public class Coupon {
    @TableId(type = IdType.AUTO) private Long id;
    private String name; private BigDecimal amount; private BigDecimal minAmount;
    private Integer totalCount; private Integer usedCount;
    private LocalDateTime startTime; private LocalDateTime endTime;
    private Integer status;
    @TableField(fill = FieldFill.INSERT) private LocalDateTime createTime;
}
