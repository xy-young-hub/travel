package com.resterant.travel.utils;

import java.util.UUID;

/**
 * 全局 ID 工具（雪花算法 + UUID）。
 *
 * 雪花算法就是把 64 位 long 拆成四段：
 *
 * 0 | 41 位时间戳 | 5 位机房号 | 5 位机器号 | 12 位序列号
 *
 * 每毫秒可以生成 4096 个，单机唯一；时间戳在高位，所以 ID 是递增的。
 *
 * 注意：这是独立工具类，业务表目前还是 MySQL 自增主键，没有接入。
 */
public final class GlobalIdGenerator {

    /** 起始时间：2024-01-01 00:00:00 UTC，把时间戳位数省下来，可以用更久 */
    private static final long EPOCH = 1704067200000L;

    /** 机房号（0~31），多机房部署时改这个 */
    private static final long DATACENTER_ID = 1L;

    /** 机器号（0~31），多机器部署时改这个 */
    private static final long WORKER_ID = 1L;

    /** 序列号用 12 位，所以每毫秒最多 4096 个 */
    private static final long SEQUENCE_MASK = 4095L;

    private static long lastTimestamp = -1L;
    private static long sequence = 0L;

    private GlobalIdGenerator() {
    }

    /**
     * 生成一个雪花 ID。
     * synchronized 保证多线程下序列号不会乱。
     */
    public static synchronized long nextId() {
        long now = System.currentTimeMillis();

        // 系统时间被往回调了，直接报错，避免生成重复 ID
        if (now < lastTimestamp) {
            throw new IllegalStateException("系统时钟回拨，拒绝生成 ID");
        }

        if (now == lastTimestamp) {
            // 同一毫秒内，序列号 +1
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                // 这一毫秒的 4096 个用完了，等下一毫秒
                while (now <= lastTimestamp) {
                    now = System.currentTimeMillis();
                }
            }
        } else {
            // 新的一毫秒，序列号从 0 开始
            sequence = 0L;
        }

        lastTimestamp = now;

        // 把四段拼起来
        return ((now - EPOCH) << 22)      // 时间戳放最高位
                | (DATACENTER_ID << 17)   // 机房号
                | (WORKER_ID << 12)       // 机器号
                | sequence;               // 序列号
    }

    /** 标准 UUID（带横线，36 位） */
    public static String uuid() {
        return UUID.randomUUID().toString();
    }

    /** 去掉横线的 UUID（32 位） */
    public static String uuidNoDash() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** 带业务前缀的短 ID，例如 order_3f2a9c7d8e1b4a60 */
    public static String uuidWithPrefix(String prefix) {
        String p = (prefix == null || prefix.trim().isEmpty()) ? "" : prefix + "_";
        return p + uuidNoDash().substring(0, 16);
    }
}
