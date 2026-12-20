package com.resterant.travel.TravelMQ.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * MQ 消费幂等。
 *
 * RabbitMQ 是「至少投递一次」，同一条消息可能被投多次（网络抖动、nack 重投）。
 * 这里用 (message_id, consumer) 唯一键兜底：第一次插入成功 → 继续处理；
 * 插入冲突（DuplicateKeyException）→ 说明消费过，直接跳过。
 */
@Component
public class MqIdempotent {

    private static final Logger log = LoggerFactory.getLogger(MqIdempotent.class);

    private final JdbcTemplate jdbcTemplate;

    public MqIdempotent(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * @return true = 第一次消费，可以继续；false = 重复消息，跳过
     */
    public boolean tryConsume(String messageId, String consumer) {
        String id = (messageId == null || messageId.isBlank())
                ? UUID.randomUUID().toString()
                : messageId;
        try {
            jdbcTemplate.update(
                    "INSERT INTO mq_consume_log(message_id, consumer, status) VALUES (?, ?, 'DONE')",
                    id, consumer);
            return true;
        } catch (DuplicateKeyException e) {
            log.info("重复消费已跳过: consumer={} messageId={}", consumer, id);
            return false;
        }
    }
}
