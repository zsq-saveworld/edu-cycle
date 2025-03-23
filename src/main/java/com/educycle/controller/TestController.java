package com.educycle.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// src/main/java/com/educycle/controller/TestController.java
@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "公共接口访问成功";
    }

    @GetMapping("/private")
    public String privateEndpoint() {
        return "受保护接口访问成功";
    }
}