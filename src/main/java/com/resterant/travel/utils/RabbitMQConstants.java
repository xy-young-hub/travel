package com.resterant.travel.utils;

/**
 * RabbitMQ 常量定义
 *
 * 命名规范：
 *  - 交换机：业务名.类型（travel.like / travel.comment）
 *  - 队列：queue.xxx 前缀（queue.event.db / queue.event.notify.like）
 */
public class RabbitMQConstants {

    // ===== 交换机 =====
    /** 点赞交换机（Fanout） */
    public static final String NOTIFICATION_EXCHANGE_LIKE = "travel.like";

    /** 评论交换机（Fanout） */
    public static final String NOTIFICATION_EXCHANGE_COMMENT = "travel.comment";

    // ===== 队列 =====
    /** 点赞落库队列（异步写 post_like + 更新 like_count） */
    public static final String DB_QUEUE = "queue.event.db";

    /** 点赞通知队列 */
    public static final String NOTIFY_LIKE_QUEUE = "queue.event.notify.like";

    /** 评论通知队列 */
    public static final String NOTIFY_COMMENT_QUEUE = "queue.event.notify.comment";
}