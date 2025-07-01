package com.ecadmin.market.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 配置类用于设置跨域资源共享(CORS)
 * 跨域资源共享是一种机制，它允许一个用户代理（通常是浏览器）在跨域HTTP请求中从另一个域获取资源
 * 这对于前端应用尤其重要，因为它允许前端应用与后端服务进行通信，即使它们部署在不同的域上
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    /**
     * 跨域映射配置
     * 该方法配置了跨域请求的处理规则，使得指定来源的请求可以访问受保护的资源
     *
     * @param registry CorsRegistry对象，用于注册跨域映射
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 对所有路径启用跨域处理
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173","http://123.249.29.130:5173","http://123.249.29.130:80","http://123.249.29.130")
                .allowedMethods("*") // 允许所有方法
                .allowedHeaders("*") // 允许所有头部
                .exposedHeaders("Authorization") // 暴露授权头
                .allowCredentials(true) // 允许携带凭据的请求
                .maxAge(3600); // 预检请求的缓存时间
    }
}
