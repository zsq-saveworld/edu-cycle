package com.educycle.config;

import com.educycle.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

/**
 * Spring Security配置类
 * 配置了JWT认证过滤器、密码编码器以及跨域资源共享(CORS)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 配置SecurityFilterChain bean
     * 主要负责安全相关的配置，如禁用CSRF、配置CORS、请求授权规则、会话管理以及添加JWT过滤器
     *
     * @param http HttpSecurity对象，用于配置安全设置
     * @return SecurityFilterChain对象，用于应用安全配置
     * @throws Exception 配置过程中可能抛出的异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())  // 禁用CSRF，因为使用JWT认证
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))  // 配置CORS
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/test/**",
                                "/error",
                                "/uploads/**",
                                "/goods/**",
                                "/api/goods/**",
                                "/api/goods/{id}",
                                "/api/order/**",
                                "/doc.html",
                                "/webjars/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/swagger-ui/**",
                                "/v2/api-docs/**",
                                "/api/xiaozhi/chat",
                                "/xiaozhi/**"
                        ).permitAll()  // 允许所有用户访问指定路径
                        .anyRequest().authenticated()  // 其他所有请求都需要认证
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // 无状态会话管理
                )
                // 添加JWT过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 创建密码编码器
     * 使用BCrypt进行密码加密
     *
     * @return PasswordEncoder对象，用于密码加密
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置跨域资源共享(CORS)
     * 定义了允许的前端地址、HTTP方法、请求头等
     *
     * @return CorsConfigurationSource对象，用于CORS配置
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许的前端地址
        config.setAllowedOrigins(Arrays.asList(
                "http://localhost:5173",    // Vite默认前端地址
                "http://127.0.0.1:5173",
                "http://localhost:8080"
        ));
        // 允许所有HTTP方法（根据需求调整）
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许所有请求头
        config.setAllowedHeaders(Arrays.asList("*"));
        // 允许携带凭证（如cookies）
        config.setAllowCredentials(true);
        // 暴露响应头（可选）
        config.setExposedHeaders(Arrays.asList("Authorization", "Content-Disposition"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);  // 应用到所有路径
        return source;
    }
}