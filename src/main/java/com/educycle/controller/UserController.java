package com.educycle.controller;

import com.educycle.DTO.UserUpdateDTO;
import com.educycle.entity.User;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;

    // 修改后的用户信息接口
    // UserController.java 新增字段返回
    @GetMapping("/info")
    public ResponseEntity<?> getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);

        // 构建标准响应结构
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("data", Map.of(
                "username", user.getUsername(),
                "nickname", user.getNickname() != null ? user.getNickname() : user.getUsername(),
                "gender", user.getGender() != null ? user.getGender() : 0,
                "birthday", user.getBirthday(),
                "bio", user.getBio() != null ? user.getBio() : "",
                "avatar", user.getAvatar() != null ? user.getAvatar() : "/default-avatar.png"
        ));

        return ResponseEntity.ok(response);
    }

    @PutMapping("/info")
    public ResponseEntity<?> updateUserInfo(@RequestBody UserUpdateDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        userService.updateUserInfo(username, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/test")
    public ResponseEntity<?> testEndpoint() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(
                Map.of(
                        "username", username,
                        "backendTime", LocalDateTime.now()
                )
        );
    }

}