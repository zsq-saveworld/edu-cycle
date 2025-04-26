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
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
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
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        data.put("gender", user.getGender() != null ? user.getGender() : 0);
        data.put("birthday", user.getBirthday());
        data.put("bio", user.getBio() != null ? user.getBio() : "");
        data.put("avatar", user.getAvatar() != null ? user.getAvatar() : "/default-avatar.png");
        data.put("dorm", user.getDorm() != null ? user.getDorm() : "");
        data.put("avgShippingDays", user.getAvgShippingDays() != null ? user.getAvgShippingDays() : 3);
        data.put("rating", user.getRating() != null ? user.getRating() : 5.0);
        data.put("completedOrders", user.getCompletedOrders() != null ? user.getCompletedOrders() : 0);
        data.put("positiveFeedbackRate", user.getPositiveFeedbackRate() != null ? user.getPositiveFeedbackRate() : 100.00);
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

    /**
     * 头像上传功能
     * @param file
     * @return
     */
    @PostMapping("/avatar")
    public ResponseEntity<?> uploadAvatar(@RequestParam("avatar") MultipartFile file) {
        try {
            // 获取当前用户
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userService.findByUsername(username);

            String uploadDir = "src/assets/uploads/";
            Path dirPath = Paths.get(uploadDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID() + fileExtension;

            // 保存文件
            Path filePath = dirPath.resolve(newFilename);
            Files.copy(file.getInputStream(), filePath);

            // 构建访问路径
            String accessPath = "/uploads/" + newFilename;

            // 更新用户头像路径
            user.setAvatar(accessPath);
            userService.updateAvatar(user);
            System.out.println("当前工作目录：" + System.getProperty("user.dir"));
            System.out.println("目标存储路径：" + dirPath.toAbsolutePath());
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "头像上传成功",
                    "data", Map.of("url", accessPath)
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "code", 500,
                    "message", "文件上传失败: " + e.getMessage()
            ));
        }
    }
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Integer userId) {
        User user = userService.findByUserId(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }
}
