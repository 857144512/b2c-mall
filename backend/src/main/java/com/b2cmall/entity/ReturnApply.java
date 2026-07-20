package com.b2cmall.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @TableName("t_return_apply")
public class ReturnApply {
    @TableId(type = IdType.AUTO) private Long id;
    private Long orderId; private Long userId; private String reason; private Integer status;
    @TableField(fill = FieldFill.INSERT) private LocalDateTime createTime;
}
