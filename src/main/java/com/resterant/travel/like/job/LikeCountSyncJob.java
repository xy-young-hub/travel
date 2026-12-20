package com.resterant.travel.like.job;

import com.resterant.travel.utils.RedisConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 点赞计数定时回写。
 *
 * 点赞时只改 Redis（post:like:count:{id}），每 30 秒把变化的计数批量刷到 MySQL 的 post.like_count。
 * 好处：点赞是高频写，直接 UPDATE 同一行会造成热点行锁竞争；批量回写把 N 次写合并成 1 次。
 */
@Component
public class LikeCountSyncJob {

    private static final Logger log = LoggerFactory.getLogger(LikeCountSyncJob.class);

    private static final String PATTERN = RedisConstants.COUNT_HIT_TTL + "*";

    private final StringRedisTemplate stringRedisTemplate;
    private final JdbcTemplate jdbcTemplate;

    public LikeCountSyncJob(StringRedisTemplate stringRedisTemplate, JdbcTemplate jdbcTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Scheduled(fixedDelay = 30_000, initialDelay = 30_000)
    public void flush() {
        Set<String> keys;
        try {
            keys = stringRedisTemplate.keys(PATTERN);
        } catch (Exception e) {
            log.warn("扫描点赞计数 key 失败: {}", e.getMessage());
            return;
        }
        if (keys == null || keys.isEmpty()) {
            return;
        }

        int updated = 0;
        for (String key : keys) {
            try {
                String value = stringRedisTemplate.opsForValue().get(key);
                if (value == null) {
                    continue;
                }
                Long postId = Long.valueOf(key.substring(RedisConstants.COUNT_HIT_TTL.length()));
                long count = Long.parseLong(value);
                updated += jdbcTemplate.update("UPDATE post SET like_count = ? WHERE id = ?", count, postId);
            } catch (Exception e) {
                log.warn("回写点赞计数失败 key={}: {}", key, e.getMessage());
            }
        }
        if (updated > 0) {
            log.info("点赞计数回写完成，更新 {} 行", updated);
        }
    }
}
