package com.educycle.entity;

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
    // User.java 新增字段
    private String nickname;
    private Integer gender;
    private String bio;
    private Date birthday;
    private String dorm;

// 自动生成getter/setter（使用Lombok的@Data）
}