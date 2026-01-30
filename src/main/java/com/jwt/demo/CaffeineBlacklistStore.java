package com.jwt.demo;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import com.github.benmanes.caffeine.cache.RemovalCause;
import com.github.benmanes.caffeine.cache.RemovalListener;
import java.time.Duration;
import java.time.Instant;

public class CaffeineBlacklistStore implements BlacklistStore {

    // Caffeine 缓存，用于存储 JWT 黑名单（key：jti，value：过期时间 Instant）
    private final Cache<String, Instant> cache;

    /**
     * 构造方法，初始化 Caffeine 缓存配置
     */
    public CaffeineBlacklistStore() {
        this.cache = Caffeine.newBuilder()
                // 自定义过期策略：根据 JWT 自身的过期时间设置缓存过期
                .expireAfter(new Expiry<String, Instant>() {
                    @Override
                    public long expireAfterCreate(String key, Instant value, long currentTime) {
                        // 计算当前时间到 JWT 过期时间的剩余纳秒数，保证不返回负数
                        long remainingNanos = Duration.between(Instant.now(), value).toNanos();
                        return Math.max(0, remainingNanos);
                    }

                    @Override
                    public long expireAfterUpdate(String key, Instant value, long currentTime, long currentDuration) {
                        // 更新时保持原有过期时间，不做修改
                        return currentDuration;
                    }

                    @Override
                    public long expireAfterRead(String key, Instant value, long currentTime, long currentDuration) {
                        // 读取时不延长过期时间，保持原有过期策略
                        return currentDuration;
                    }
                })
                // 缓存移除监听器：打印被移除的缓存信息（用于调试和日志记录）
                .removalListener(new RemovalListener<Object, Object>() {
                    @Override
                    public void onRemoval(Object key, Object value, RemovalCause cause) {
                        System.err.printf("缓存key=%s, value=%s被移除，原因:%s%n", key, value, cause);
                    }
                })
                .build();
    }

    /**
     * 向黑名单缓存中添加 JWT 唯一标识和对应的过期时间
     * @param jti JWT 的唯一标识
     * @param expiresAt JWT 的过期时间
     */
    @Override
    public void add(String jti, Instant expiresAt) {
        // 将 Token 唯一标识加入黑名单缓存
        cache.put(jti, expiresAt);
    }

    /**
     * 判断指定 JWT 唯一标识是否存在于黑名单中
     * @param jti JWT 的唯一标识
     * @return 存在返回 true，不存在返回 false
     */
    @Override
    public boolean contains(String jti) {
        Instant jtiPresent = cache.getIfPresent(jti);
        return jtiPresent != null;
    }
}
