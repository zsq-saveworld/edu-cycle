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
}