package com.jwt.demo;

import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;
import java.time.Instant;

public class RedisBlacklistStore implements BlacklistStore {

    // Redis 操作模板类，用于操作字符串类型的 Redis 数据
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 构造方法，注入 StringRedisTemplate 依赖
     * @param stringRedisTemplate Redis 字符串操作模板类
     */
    public RedisBlacklistStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 向 Redis 黑名单中添加 JWT 唯一标识，并设置对应过期时间
     * @param jti JWT 的唯一标识
     * @param expiresAt JWT 的过期时间
     */
    @Override
    public void add(String jti, Instant expiresAt) {
        // 入参非空校验，避免空指针异常
        if (jti == null || expiresAt == null) {
            return;
        }

        // 计算当前时间到 JWT 过期时间的剩余时长
        Duration ttl = Duration.between(Instant.now(), expiresAt);

        // 若剩余时长小于等于 0，无需存入 Redis（已过期）
        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }

        // 将 JWT 唯一标识存入 Redis，值标记为 "revoked"（已注销），并设置过期时间
        stringRedisTemplate.opsForValue().set(jti, "revoked", ttl);
    }

    /**
     * 判断指定 JWT 唯一标识是否存在于 Redis 黑名单中
     * @param jti JWT 的唯一标识
     * @return 存在返回 true，不存在返回 false
     */
    @Override
    public boolean contains(String jti) {
        // 非空校验 + 判断 Redis 中是否存在该 key，避免空指针异常
        return jti != null && Boolean.TRUE.equals(stringRedisTemplate.hasKey(jti));
    }
}
