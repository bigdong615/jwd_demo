package com.jwt.demo;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

/**
 * 注销接口控制器
 * 处理用户注销请求，将当前有效的 JWT Token 加入黑名单
 */
@RestController
@RequestMapping("/auth")
public class LogoutController {

    // JWT 黑名单存储（动态注入，支持 Caffeine/Redis 实现）
    private final BlacklistStore blacklistStore;

    // JWT 工具类（依赖注入，用于解析 Token）
    private final JwtUtils jwtUtils;

    /**
     * 构造方法，注入所需依赖
     * @param blacklistStore JWT 黑名单存储实现类
     * @param jwtUtils JWT 生成与解析工具类
     */
    public LogoutController(BlacklistStore blacklistStore, JwtUtils jwtUtils) {
        this.blacklistStore = blacklistStore;
        this.jwtUtils = jwtUtils;
    }

    /**
     * 处理注销请求，将 Token 加入黑名单使其失效
     * @param header 请求头中的 Authorization 字段（携带 Bearer Token）
     * @return 响应实体，返回注销结果状态
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String header) {
        // 校验请求头是否存在，且是否以 "Bearer " 开头
        if (header != null && header.startsWith("Bearer ")) {
            // 截取 Bearer 后的 Token 字符串（去除前 7 个字符）
            String token = header.substring(7);

            try {
                // 解析 Token 获取负载数据
                Claims claims = this.jwtUtils.parseToken(token);
                // 提取 Token 唯一标识 jti
                String jti = claims.getId();
                // 提取 Token 过期时间
                Date exp = claims.getExpiration();

                // 非空校验后，将 jti 和过期时间加入黑名单
                if (jti != null && exp != null) {
                    blacklistStore.add(jti, exp.toInstant());
                }

                // 注销成功，返回 success
                return ResponseEntity.ok("success");
            } catch (JwtException e) {
                // Token 解析失败，返回异常信息
                return ResponseEntity.ok("error: " + e.getMessage());
            }
        }

        // 请求头不合法，返回默认错误提示
        return ResponseEntity.ok("error");
    }
}
