package com.ecadmin.market.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class UserUpdateDTO {
    private String nickname;
    private Integer gender;
    private String bio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date birthday;
    private String dorm;
}