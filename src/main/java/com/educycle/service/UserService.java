package com.educycle.service;

import com.educycle.entity.User;

public interface UserService {
    User findByUsername(String username);
    void register(String username, String password);
    boolean checkPassword(String rawPassword, String encodedPassword);
}