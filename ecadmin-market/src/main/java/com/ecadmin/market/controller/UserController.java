package com.ecadmin.market.controller;

import com.ecadmin.market.DTO.UserUpdateDTO;
import com.ecadmin.market.entity.User;
import com.ecadmin.market.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;

import java.util.Map;
import java.util.UUID;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;

// 用户控制器，处理与用户相关的API请求
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;
    
    // 添加OSS配置参数注入
    @Value("${oss.endpoint}")
    private String endpoint;
    
    @Value("${oss.access-key-id}")
    private String accessKeyId;
    
    @Value("${oss.access-key-secret}")
    private String accessKeySecret;
    
    @Value("${oss.bucket}")
    private String bucket;
    
    @Value("${oss.base-url}")
    private String baseUrl;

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
        data.put("avatar", user.getAvatar() != null ? user.getAvatar() : "/uploads/user.png");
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
     * 头像上传功能（修改为OSS存储）
     * @param file
     * @return
     */
    @PostMapping("/avatar")
    public ResponseEntity<?> uploadAvatar(@RequestParam("avatar") MultipartFile file) {
        OSS ossClient = null;
        try {
            // 获取当前用户
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userService.findByUsername(username);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("code", 404, "message", "用户不存在"));
            }

            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("code", 400, "message", "文件为空"));
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = FilenameUtils.getExtension(originalFilename);
            String newFilename = UUID.randomUUID() + "." + fileExtension;
            
            // 构建OSS对象名称: uploads/文件名
            String objectName = "uploads/" + newFilename;

            // 创建OSS客户端实例
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            
            // 上传文件到OSS
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucket, objectName, file.getInputStream());
            ossClient.putObject(putObjectRequest);
            
            // 构建完整的图片URL
            String accessPath = baseUrl + objectName;

            // 更新用户头像路径
            user.setAvatar(accessPath);
            userService.updateAvatar(user);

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
        } finally {
            // 关闭OSS客户端
            if (ossClient != null) {
                ossClient.shutdown();
            }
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
