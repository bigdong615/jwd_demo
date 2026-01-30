package com.jwt.demo;

import java.time.Instant;

/**
 * JWT 黑名单存储接口
 * 用于管理已失效（如注销）的 JWT 唯一标识，防止其被重复使用
 */
public interface BlacklistStore {

    /**
     * 向黑名单中添加 JWT 唯一标识，并设置其过期时间
     * @param jti JWT 的唯一标识（对应 JWT 中的 jti 字段）
     * @param expiresAt JWT 的过期时间戳
     */
    void add(String jti, Instant expiresAt);

    /**
     * 判断指定的 JWT 唯一标识是否存在于黑名单中
     * @param jti JWT 的唯一标识（对应 JWT 中的 jti 字段）
     * @return 存在返回 true，不存在返回 false
     */
    boolean contains(String jti);
}
