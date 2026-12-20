package com.resterant.travel.utils;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 基于 Redis 自增的全局 ID。
 *
 * 拼法很简单：
 *   高位放「当前秒数 - 2023-01-01」，低位放「Redis 里当天的自增号」，拼成一个 long。
 *
 * 唯一性：
 *   1. 同一秒内，靠 Redis 的 INCR 区分（Redis 是原子的，多台机器共用一个 key 也不会重复）
 *   2. 不同秒，时间戳不同，高位就不同
 *   3. 跨天时序列号从 1 重新开始，但时间戳变了，也不会撞
 *
 * 依赖 Redis：拿不到 Redis 就没法生成（可以改用 GlobalIdGenerator 的雪花算法兜底）。
 */
@Component
public class RedisIdWorker {

    /** 起始时间戳：2023-01-01 00:00:00 UTC（秒） */
    private static final long BEGIN_TIMESTAMP = 1672531200L;

    /** 序列号占低 32 位，一天最多 42 亿个 */
    private static final int COUNT_BITS = 32;

    /** Redis key 前缀 */
    private static final String KEY_PREFIX = "icr:";

    /** 日期格式：每天一个 key */
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final StringRedisTemplate stringRedisTemplate;

    public RedisIdWorker(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * @param keyPrefix 业务前缀，如 "order"、"post"（不同业务用不同的 key，互不干扰）
     * @return 全局唯一、趋势递增的 long
     */
    public long nextId(String keyPrefix) {
        if (keyPrefix == null || keyPrefix.trim().isEmpty()) {
            throw new IllegalArgumentException("业务前缀不能为空");
        }

        // 1. 当前秒数 - 起始时间 = 高位
        LocalDateTime now = LocalDateTime.now();
        long timestamp = now.toEpochSecond(ZoneOffset.UTC) - BEGIN_TIMESTAMP;

        // 2. Redis 里当天的自增号 = 低位（key 不存在时 Redis 当成 0，再 +1）
        String date = now.format(DAY_FORMAT);
        Long count = stringRedisTemplate.opsForValue().increment(KEY_PREFIX + keyPrefix + ":" + date);
        if (count == null) {
            throw new IllegalStateException("生成序列号失败：Redis 返回空");
        }

        // 3. 拼起来：时间戳左移 32 位，低 32 位放自增号
        return (timestamp << COUNT_BITS) | count;
    }

    /** 通用 ID（不区分业务时使用） */
    public long nextId() {
        return nextId("travel");
    }
}
