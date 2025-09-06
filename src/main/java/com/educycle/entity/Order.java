package com.educycle.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("orders")
public class Order {
    @TableId(type = IdType.ASSIGN_UUID) // 使用UUID生成策略
    private String orderId;

    private Integer buyerId;
    private Integer goodsId;
    private BigDecimal amount;
    private String status; // 使用数据库定义的枚举值
    private String dorm;
    private String phone;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    // 非数据库字段
    @TableField(exist = false)
    private Goods goods;
    @TableField(exist = false)
    private User seller;
    @TableField(exist = false)
    private User buyer;
}