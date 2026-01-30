package com.jwt.demo;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 黑名单过滤器
 * 拦截请求验证 Token 是否已被加入黑名单（已回收），确保注销的 Token 无法继续使用
 */
@Component
public class BlacklistFilter extends OncePerRequestFilter {

    // JWT 黑名单存储（动态注入，支持 Caffeine/Redis 实现）
    private final BlacklistStore blacklistStore;

    // JWT 工具类（依赖注入，用于解析 Token）
    private final JwtUtils jwtUtils;

    /**
     * 构造方法，注入所需依赖
     * @param blacklistStore JWT 黑名单存储实现类
     * @param jwtUtils JWT 生成与解析工具类
     */
    public BlacklistFilter(BlacklistStore blacklistStore, JwtUtils jwtUtils) {
        this.blacklistStore = blacklistStore;
        this.jwtUtils = jwtUtils;
    }

    /**
     * 核心过滤逻辑（每个请求仅执行一次）
     * @param request  Http 请求对象
     * @param response Http 响应对象
     * @param chain    过滤器链，用于传递请求到下一个过滤器/处理器
     * @throws ServletException Servlet 相关异常
     * @throws IOException      IO 流相关异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // 从请求头中获取 Authorization 字段
        String header = request.getHeader("Authorization");

        // 仅处理带有有效 Bearer Token 的请求
        if (header != null && header.startsWith("Bearer ")) {
            // 截取 Bearer 后的 Token 字符串（去除前 7 个字符）
            String token = header.substring(7);

            try {
                // 解析 Token 获取负载数据
                Claims claims = this.jwtUtils.parseToken(token);
                // 提取 Token 唯一标识 jti
                String jti = claims.getId();

                // 验证 jti 非空且是否存在于黑名单中
                if (jti == null || blacklistStore.contains(jti)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    WebUtils.out(response, "Token已被回收");
                    return;
                }
            } catch (JwtException e) {
                // Token 解析失败（签名无效、已过期等）
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                WebUtils.out(response, "无效Token");
                return;
            }
        }

        // 验证通过，继续执行过滤器链（放行请求）
        chain.doFilter(request, response);
    }
}
