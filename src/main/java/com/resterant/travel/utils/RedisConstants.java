package com.resterant.travel.utils;

/**
 * Redis 常量类
 */
public class RedisConstants {
    
    /**
     * 登录用户 Redis key 前缀
     */
    public static final String LOGIN_USER_KEY = "login:token:";
    
    /**
     * 登录用户 TTL（分钟）
     */
    public static final Long LOGIN_USER_TTL = 30L;



    /**

     * 用户信息缓存 key 前缀
     */
    public static final String USER_INFO_KEY = "user:info:";
    
    /**
     * 用户信息缓存 TTL（分钟）
     */
    public static final Long USER_INFO_TTL = 60L;
    
    /**
     * 帖子详情缓存 key 前缀
     */
    public static final String POST_CACHE_KEY = "post:cache:";
    
    /**
     * 帖子详情缓存 TTL（分钟）
     */
    public static final Long POST_CACHE_TTL = 10L;
    
    /**
     * 热门帖子排行榜 key（使用ZSet维护）
     */
    public static final String HOT_POST_KEY = "post:hot:top10";
    
    /**
     * 热门帖子缓存 TTL（分钟）
     */
    public static final Long HOT_POST_TTL = 10L;
    
    /**
     * 帖子点赞 Redis key 前缀
     */
    public static final String POST_LIKE_KEY = "post:like:";
    
    /**
     * 分布式锁前缀
     */
    public static final String LOCK_KEY = "lock:";
    
    /**
     * 缓存空值 TTL（分钟）
     */
    public static final Long CACHE_NULL_TTL = 2L;
    /*
    * Zset
    * */
    public static final String COUNT_HIT_TTL = "post:like:count:";
}
