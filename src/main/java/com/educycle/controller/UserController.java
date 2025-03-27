package com.educycle.controller;

import com.educycle.DTO.UserUpdateDTO;
import com.educycle.entity.User;
import com.educycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    // UserController.java 修改后的/info接口
    @GetMapping("/info")
    public ResponseEntity<?> getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of(
                    "code", 404,
                    "message", "用户不存在"
            ));
        }

        // 构建标准化响应
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        data.put("gender", user.getGender() != null ? user.getGender() : 0);
        data.put("birthday", user.getBirthday());
        data.put("bio", user.getBio() != null ? user.getBio() : "");
        data.put("avatar", user.getAvatar() != null ? user.getAvatar() : "/default-avatar.png");

        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "success",
                "data", data
        ));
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