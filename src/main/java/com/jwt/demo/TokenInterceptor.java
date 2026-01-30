package com.jwt.demo;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT Token 拦截器
 * 拦截请求并验证 Authorization 头中的 JWT Token 有效性
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

    // JWT 工具类（依赖注入）
    private final JwtUtils jwtUtils;

    /**
     * 构造方法，注入 JwtUtils 依赖
     * @param jwtUtils JWT 生成与解析工具类
     */
    public TokenInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    /**
     * 请求处理前拦截，验证 JWT Token 有效性
     * @param request  Http 请求对象
     * @param response Http 响应对象
     * @param handler  处理器（Controller 方法等）
     * @return 验证通过返回 true，验证失败返回 false
     * @throws Exception 拦截过程中的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取 Authorization 字段
        String header = request.getHeader("Authorization");

        // 校验请求头是否存在，且是否以 "Bearer " 开头
        if (header == null || !header.startsWith("Bearer ")) {
            WebUtils.out(response, "非法访问");
            return false;
        }

        // 截取 Bearer 后的 Token 字符串（去除前 7 个字符）
        String token = header.substring(7);

        try {
            // 解析 Token，验证其有效性（签名、过期时间等）
            this.jwtUtils.parseToken(token);
        } catch (Exception e) {
            // 解析失败，返回无效 Token 提示
            WebUtils.out(response, "无效Token");
            return false;
        }

        // Token 验证通过，放行请求
        return true;
    }
}
