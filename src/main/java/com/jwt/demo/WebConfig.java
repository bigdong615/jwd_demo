package com.jwt.demo;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 全局配置类
 * 用于注册拦截器、配置资源映射等 Web 相关配置
 */
@Component
public class WebConfig implements WebMvcConfigurer {

    // JWT Token 拦截器（依赖注入）
    private final TokenInterceptor tokenInterceptor;

    /**
     * 构造方法，注入 TokenInterceptor 拦截器依赖
     * @param tokenInterceptor JWT Token 验证拦截器
     */
    public WebConfig(TokenInterceptor tokenInterceptor) {
        this.tokenInterceptor = tokenInterceptor;
    }

    /**
     * 注册自定义拦截器，配置拦截路径
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Token 拦截器，拦截所有 /api/** 开头的请求
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/api/**");
    }
}
