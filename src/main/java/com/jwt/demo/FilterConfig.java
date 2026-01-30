package com.jwt.demo;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 过滤器注册配置类
 * 用于将自定义过滤器注册到 Spring 容器，并配置过滤路径等属性
 */
@Configuration
public class FilterConfig {

    /**
     * 注册 JWT 黑名单过滤器
     * @param filter 注入自定义的 BlacklistFilter 过滤器实例
     * @return 过滤器注册 Bean，包含过滤配置信息
     */
    @Bean
    FilterRegistrationBean<BlacklistFilter> blacklistFilterRegistration(BlacklistFilter filter) {
        // 初始化过滤器注册 Bean，传入自定义过滤器
        FilterRegistrationBean<BlacklistFilter> reg = new FilterRegistrationBean<>(filter);

        // 配置过滤路径：拦截所有请求（/*）
        reg.addUrlPatterns("/*");

        return reg;
    }
}
