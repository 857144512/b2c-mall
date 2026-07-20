package com.b2cmall.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @TableName("t_user_coupon")
public class UserCoupon {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId; private Long couponId; private Integer used;
    @TableField(fill = FieldFill.INSERT) private LocalDateTime createTime;
}
