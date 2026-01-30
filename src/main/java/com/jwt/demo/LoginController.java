package com.jwt.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录接口控制器
 * 处理用户登录请求，生成并返回 JWT Token
 */
@RestController
@RequestMapping("/login")
public class LoginController {

    // JWT 工具类（依赖注入，用于生成 Token）
    private final JwtUtils jwtUtils;

    /**
     * 构造方法，注入 JwtUtils 依赖
     * @param jwtUtils JWT 生成与解析工具类
     */
    public LoginController(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    /**
     * 处理登录请求，生成包含用户名的 JWT Token
     * @param username 登录用户名
     * @return 响应实体，包含生成的 JWT Token 字符串
     */
    @GetMapping
    public ResponseEntity<?> login(
            // 优化：明确标注 @RequestParam，指定参数名，添加默认值避免 null
            @RequestParam(value = "username", defaultValue = "guest") String username
    ) {
        // 修复：使用 HashMap 替代 Map.of()，兼容可能的 null（即使有默认值，也更安全）
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);

        // 生成 JWT Token 并返回（此时 jwtUtils 已被正常注入，不会为 null）
        String jwtToken = this.jwtUtils.generateToken(claims);
        return ResponseEntity.ok(jwtToken);
    }
}
