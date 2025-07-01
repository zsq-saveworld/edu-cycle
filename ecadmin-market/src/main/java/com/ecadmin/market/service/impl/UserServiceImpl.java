package com.ecadmin.market.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ecadmin.market.DTO.UserUpdateDTO;
import com.ecadmin.market.entity.User;
import com.ecadmin.market.mapper.UserMapper;
import com.ecadmin.market.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户对象，如果未找到则返回null
     */
    @Override
    public User findByUsername(String username) {
        return userMapper.selectOne(new QueryWrapper<User>().eq("username", username));
    }

    /**
     * 用户注册方法
     *
     * @param username 用户名
     * @param password 明文密码
     * 新增：将用户名设为默认昵称
     */
    @Override
    public void register(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(username); // 新增：将用户名设为默认昵称
        userMapper.insert(user);
    }

    /**
     * 检查密码是否匹配
     *
     * @param rawPassword 用户输入的明文密码
     * @param encodedPassword 数据库中存储的加密密码
     * @return 如果密码匹配返回true，否则返回false
     */
    @Override
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 更新用户信息
     *
     * @param username 用户名
     * @param dto 包含用户更新信息的数据传输对象
     */
    @Override
    public void updateUserInfo(String username, UserUpdateDTO dto) {
        User user = findByUsername(username);
        user.setNickname(dto.getNickname());
        user.setGender(dto.getGender());
        user.setBio(dto.getBio());
        user.setBirthday(dto.getBirthday());
        user.setDorm(dto.getDorm());
        userMapper.updateById(user);
    }


    @Override
    public void updateAvatar(User user) {
        userMapper.updateById(user);
    }

    @Override
    public User findByUserId(Integer userId) {
        return userMapper.selectById(userId);
    }


}
