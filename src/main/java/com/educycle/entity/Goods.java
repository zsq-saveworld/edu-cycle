package com.educycle.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@TableName("goods")
public class Goods {
    @TableId(type = IdType.AUTO)
    private Integer goodsId;

    private Integer userId;

    // 使用枚举类型（需要与数据库enum匹配）
    private String category; // 实际开发建议使用枚举类

    private String description;

    private BigDecimal price;

    private BigDecimal discountPrice;

    @TableField("`condition`") // 处理MySQL保留字冲突
    private String condition;

    private String status; // 建议使用枚举类

    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    // 非数据库字段（用于接收图片列表）
    @TableField(exist = false)
    private List<String> images;
    @TableField(exist = false) // 新增主图字段
    private String mainImage;
}