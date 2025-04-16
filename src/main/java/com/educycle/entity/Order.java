package com.educycle.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.INPUT)
    private String orderId;

    private Integer buyerId;
    private Integer goodsId;
    private BigDecimal amount;
    private String status;
    private String dorm;
    private String phone;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    // 非数据库字段（关联查询用）
    @TableField(exist = false)
    private Goods goods;
    @TableField(exist = false)
    private User seller;
    @TableField(exist = false)
    private User buyer;
}