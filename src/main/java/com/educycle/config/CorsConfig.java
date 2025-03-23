package com.educycle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173") // 添加多个允许来源
                .allowedMethods("*") // 允许所有方法
                .allowedHeaders("*")
                .exposedHeaders("Authorization") // 暴露授权头
                .allowCredentials(true)
                .maxAge(3600);
    }
}