package com.educycle.service;

import com.educycle.DTO.UserUpdateDTO;
import com.educycle.entity.User;

public interface UserService {
    User findByUsername(String username);
    void register(String username, String password);
    boolean checkPassword(String rawPassword, String encodedPassword);

    void updateUserInfo(String username, UserUpdateDTO dto);

    /**
     * 上传头像

     */

    void updateAvatar(User user);

    User findByUserId(Integer userId);
}