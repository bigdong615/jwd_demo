package com.jwt.demo;

import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import javax.crypto.spec.SecretKeySpec;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtils {
    // JWT 签名密钥
    private static final String SECRET_KEY = "aaaabbbbccccdddd1111222233334444";

    // 基于 HmacSHA256 算法构建的密钥规范
    private static final SecretKeySpec KEY = new SecretKeySpec(SECRET_KEY.getBytes(), "HmacSHA256");

    /**
     * 生成 JWT Token
     * @param claims 要存入 Token 的自定义负载数据
     * @return 生成的 JWT 字符串
     */
    public String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .id(UUID.randomUUID().toString().replace("-", ""))
                .subject("pack-xg-jwt")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60 * 60 * 1000))
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析 JWT Token，获取负载数据
     * @param token 待解析的 JWT 字符串
     * @return Token 中的负载 Claims
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 Token 中提取 ID
     * @param token 待解析的 JWT 字符串
     * @return Token 中的 ID，解析失败返回 null
     */
    public String getId(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getId();
        } catch (Exception e) {
            return null;
        }
    }
}