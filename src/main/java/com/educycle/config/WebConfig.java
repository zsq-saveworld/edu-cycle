package com.educycle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射虚拟路径到物理存储路径
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./src/assets/uploads/");
        registry.addResourceHandler("/goods/**")
                .addResourceLocations("file:./src/assets/goods/");
        // 可选：添加其他静态资源映射（如图标）
        registry.addResourceHandler("/favicon.ico")
                .addResourceLocations("classpath:/static/");
    }
}