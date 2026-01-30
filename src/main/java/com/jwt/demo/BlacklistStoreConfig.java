package com.jwt.demo;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * JWT 黑名单存储配置类
 * 根据配置文件中的 pack.jwt.blacklist.type 动态注入对应的 BlacklistStore 实现类
 */
@Configuration
public class BlacklistStoreConfig {

    /**
     * 注入 Caffeine 实现的黑名单存储 Bean
     * 当配置为 caffeine 或配置缺失时，启用该 Bean（默认实现）
     * @return CaffeineBlacklistStore 实例
     */
    @Bean
    @ConditionalOnProperty(
            prefix = "pack.jwt.blacklist",
            name = "type",
            havingValue = "caffeine",
            matchIfMissing = true
    )
    CaffeineBlacklistStore caffeineBlacklistStore() {
        return new CaffeineBlacklistStore();
    }

    /**
     * 注入 Redis 实现的黑名单存储 Bean
     * 当配置为 redis 时，启用该 Bean
     * @param stringRedisTemplate Spring 提供的 Redis 字符串操作模板（自动注入）
     * @return RedisBlacklistStore 实例
     */
    @Bean
    @ConditionalOnProperty(
            prefix = "pack.jwt.blacklist",
            name = "type",
            havingValue = "redis"
    )
    RedisBlacklistStore redisBlacklistStore(StringRedisTemplate stringRedisTemplate) {
        return new RedisBlacklistStore(stringRedisTemplate);
    }
}
