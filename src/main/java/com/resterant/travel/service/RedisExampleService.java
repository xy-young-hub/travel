package com.resterant.travel.service;

import com.resterant.travel.utils.CacheClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis 使用示例服务
 * 演示如何使用 Redis 的 set 和 get 功能
 */
@Service
public class RedisExampleService {

    private final StringRedisTemplate stringRedisTemplate;
    private final CacheClient cacheClient;

    public RedisExampleService(StringRedisTemplate stringRedisTemplate, CacheClient cacheClient) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.cacheClient = cacheClient;
    }

    /**
     * 方式1：直接使用 StringRedisTemplate
     */
    public void setWithTemplate(String key, String value) {
        // 设置值（永久）
        stringRedisTemplate.opsForValue().set(key, value);
    }

    public void setWithTemplateAndExpire(String key, String value, long timeout, TimeUnit unit) {
        // 设置值并指定过期时间
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public String getWithTemplate(String key) {
        // 获取值
        return stringRedisTemplate.opsForValue().get(key);
    }

    public void deleteWithTemplate(String key) {
        // 删除键
        stringRedisTemplate.delete(key);
    }

    /**
     * 方式2：使用 CacheClient 工具类
     */
    public void setWithCacheClient(String key, Object value, long time, TimeUnit unit) {
        // 设置缓存（带过期时间）
        cacheClient.set(key, value, time, unit);
    }

    public void setLogicalExpire(String key, Object value, long time, TimeUnit unit) {
        // 设置逻辑过期缓存（Redis 中永久存在，过期时间在数据内部）
        cacheClient.setWithLogicalExpire(key, value, time, unit);
    }

    /**
     * 示例：缓存用户信息
     */
    public void cacheUserInfo(Long userId, String userInfo) {
        String key = "user:info:" + userId;
        // 缓存 30 分钟
        stringRedisTemplate.opsForValue().set(key, userInfo, 30, TimeUnit.MINUTES);
    }

    public String getUserInfo(Long userId) {
        String key = "user:info:" + userId;
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 示例：计数器功能
     */
    public Long incrementCounter(String key) {
        return stringRedisTemplate.opsForValue().increment(key);
    }

    public Long getCounter(String key) {
        String value = stringRedisTemplate.opsForValue().get(key);
        return value != null ? Long.parseLong(value) : 0L;
    }
}
