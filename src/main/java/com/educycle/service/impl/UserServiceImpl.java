package com.educycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.educycle.DTO.UserUpdateDTO;
import com.educycle.entity.User;
import com.educycle.mapper.UserMapper;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User findByUsername(String username) {
        return userMapper.selectOne(new QueryWrapper<User>().eq("username", username));
    }

    // UserServiceImpl.java 修改注册逻辑
    @Override
    public void register(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(username); // 新增：将用户名设为默认昵称
        userMapper.insert(user);
    }

    @Override
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public void updateUserInfo(String username, UserUpdateDTO dto) {
        User user = findByUsername(username);
        user.setNickname(dto.getNickname());
        user.setGender(dto.getGender());
        user.setBio(dto.getBio());
        user.setBirthday(dto.getBirthday());
        userMapper.updateById(user);
    }
}