package com.ecadmin.market.service;

import com.ecadmin.market.DTO.UserUpdateDTO;
import com.ecadmin.market.entity.User;

public interface UserService {
    User findByUsername(String username);
    void register(String username, String password);
    boolean checkPassword(String rawPassword, String encodedPassword);

    void updateUserInfo(String username, UserUpdateDTO dto);

    void updateAvatar(User user);

    User findByUserId(Integer userId);
}