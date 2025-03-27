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

// 用户控制器，处理与用户相关的API请求
@RestController
@RequestMapping("/api/user")
public class UserController {

    // 自动注入用户服务，用于处理用户相关的业务逻辑
    @Autowired
    private UserService userService;

    // 获取当前用户信息的接口
    // 该方法通过Spring Security获取当前认证用户的信息，并从数据库中检索用户详情
    @GetMapping("/info")
    public ResponseEntity<?> getCurrentUser() {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 获取用户名
        String username = authentication.getName();

        // 通过用户名查找用户
        User user = userService.findByUsername(username);
        // 如果用户不存在，返回404错误响应
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of(
                    "code", 404,
                    "message", "用户不存在"
            ));
        }

        // 构建用户信息响应数据
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        data.put("gender", user.getGender() != null ? user.getGender() : 0);
        data.put("birthday", user.getBirthday());
        data.put("bio", user.getBio() != null ? user.getBio() : "");
        data.put("avatar", user.getAvatar() != null ? user.getAvatar() : "/default-avatar.png");

        // 返回包含用户信息的成功响应
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "success",
                "data", data
        ));
    }

    // 更新当前用户信息的接口
    // 该方法接收用户更新信息的DTO，并通过用户服务更新数据库中的用户信息
    @PutMapping("/info")
    public ResponseEntity<?> updateUserInfo(@RequestBody UserUpdateDTO dto) {
        // 获取当前用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        // 调用服务层方法更新用户信息
        userService.updateUserInfo(username, dto);
        // 返回成功响应
        return ResponseEntity.ok().build();
    }

    // 测试用端点，用于验证用户认证和后台时间
    @GetMapping("/test")
    public ResponseEntity<?> testEndpoint() {
        // 获取当前用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        // 返回包含用户名和当前后台时间的响应
        return ResponseEntity.ok(
                Map.of(
                        "username", username,
                        "backendTime", LocalDateTime.now()
                )
        );
    }

}
