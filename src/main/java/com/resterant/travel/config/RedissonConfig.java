package com.resterant.travel.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson 配置（只做两件事）
 * 1. 分布式锁：帖子缓存重建时，保证只有一个线程去查数据库
 * 2. 分布式限流：AI 流式接口限制每个用户每分钟最多 5 次
 *
 * 说明：这里手动创建 RedissonClient，地址复用 application.yml 里的 spring.data.redis 配置。
 */
@Configuration
public class RedissonConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String host;

    @Value("${spring.data.redis.port:6379}")
    private int port;

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer().setAddress("redis://" + host + ":" + port);
        return Redisson.create(config);
    }
}
