package com.ecadmin.market.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("user")
public class User {
    @TableId(type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Integer userId;
    private String username;
    private String password;
    private String avatar;
    private Integer isAdmin;
    private Date createdAt;
    private String nickname;
    private Integer gender;
    private String bio;
    private Date birthday;
    private String dorm;

// 自动生成getter/setter（使用Lombok的@Data）
private Integer avgShippingDays;  // 平均发货时间(天)
    private Double rating;            // 用户星级(1-5)
    private Integer completedOrders;   // 成交数
    private Double positiveFeedbackRate; // 好评率(%)
}