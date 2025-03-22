package com.educycle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.educycle.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}