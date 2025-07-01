package com.ecadmin.market.controller;

import com.ecadmin.market.entity.User;
import com.ecadmin.market.service.UserService;
import com.ecadmin.market.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    // 内嵌请求对象
    public static class LoginRequest {
        public String username;
        public String password;
    }

    // 统一响应格式
    private Map<String, Object> buildResponse(int code, String msg, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", msg);
        response.put("data", data);
        return response;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.username);
        if (user == null) {
            return buildResponse(400, "用户未注册", null);
        }
        if (!userService.checkPassword(request.password, user.getPassword())) {
            return buildResponse(400, "密码错误", null);
        }
        String token = jwtUtils.generateToken(user.getUsername());
        return buildResponse(200, "登录成功", Map.of("token", token));
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody LoginRequest request) {
        if (userService.findByUsername(request.username) != null) {
            return buildResponse(400, "用户名已存在", null);
        }
        userService.register(request.username, request.password);
        return buildResponse(200, "注册成功", null);
    }
}