package com.educycle.controller;


import com.educycle.DTO.UserUpdateDTO;
import com.educycle.entity.User;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
    @RequestMapping("/api/user")
    public class UserController {
        @Autowired
        private UserService userService;

        // 获取当前用户信息
        @GetMapping("/info")
        public ResponseEntity<?> getCurrentUser() {
            // 从Security上下文中获取用户名
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userService.findByUsername(username);
            user.setPassword(null); // 不返回密码
            return ResponseEntity.ok(user);
        }

        // 更新用户信息
        @PutMapping("/info")
        public ResponseEntity<?> updateUserInfo(@RequestBody UserUpdateDTO dto) {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            userService.updateUserInfo(username, dto);
            return ResponseEntity.ok().build();
        }

    // UserController.java
    @GetMapping("/test")
    public ResponseEntity<?> testEndpoint(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                Map.of(
                        "username", user.getUsername(),
                        "nickname", user.getNickname(),
                        "backendTime", LocalDateTime.now()
                )
        );
    }
    }

