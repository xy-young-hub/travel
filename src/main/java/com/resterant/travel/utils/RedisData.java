package com.resterant.travel.utils;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 自定义 Redis 数据结构
 * 用于支持逻辑过期缓存
 */
public class RedisData {
    
    /**
     * 逻辑过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 实际数据
     */
    private Object data;

    public LocalDateTime getExpireTime() { return expireTime; }
    public void setExpireTime(LocalDateTime expireTime) { this.expireTime = expireTime; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}
