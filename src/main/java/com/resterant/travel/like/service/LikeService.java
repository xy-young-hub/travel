package com.resterant.travel.like.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resterant.travel.like.entity.LikeNotify;
import com.resterant.travel.like.entity.PostLike;
import com.resterant.travel.like.mapper.PostLikeMapper;
import com.resterant.travel.notification.entity.Notification;
import com.resterant.travel.notification.mapper.NotificationMapper;
import com.resterant.travel.post.mapper.PostMapper;
import com.resterant.travel.user.Dto.UserDto;
import com.resterant.travel.user.mapper.UserMapper;
import com.resterant.travel.utils.RedisConstants;
import com.resterant.travel.utils.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.resterant.travel.utils.RabbitMQConstants.NOTIFICATION_EXCHANGE_LIKE;

/**
 * 点赞服务
 *
 * 数据结构：
 *   post:like:{id}        Set    谁赞过（天然去重，一个用户只能赞一次）
 *   post:like:count:{id}  String 点赞计数（每次 +1/-1，避免每次都 SCARD）
 *   post:like:rank        ZSet   热度榜（score = 点赞数）
 *
 * 计数最终由 LikeCountSyncJob 定时批量回写 MySQL 的 post.like_count，
 * 避免每次点赞都去更新同一行造成热点行锁竞争。
 */
@Service
public class LikeService {

    private static final Logger log = LoggerFactory.getLogger(LikeService.class);

    /** 计数 key 的 TTL：7 天，够同步任务回写；过期后由 DB 兜底重建 */
    private static final long COUNT_TTL_DAYS = 7L;

    private final PostLikeMapper postLikeMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final RabbitTemplate rabbitTemplate;
    private final NotificationMapper notificationMapper;

    public LikeService(PostLikeMapper postLikeMapper,
                       StringRedisTemplate stringRedisTemplate,
                       UserMapper userMapper,
                       PostMapper postMapper,
                       RabbitTemplate rabbitTemplate,
                       NotificationMapper notificationMapper) {
        this.postLikeMapper = postLikeMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.notificationMapper = notificationMapper;
    }

    /**
     * 点赞：Set 去重 → 计数 +1 → 热度榜 +1 → MQ 异步落库 + 通知
     */
    public void likePost(Long postId) {
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Long userId = currentUser.getUserId();
        String likeKey = RedisConstants.POST_LIKE_KEY + postId;
        String countKey = RedisConstants.COUNT_HIT_TTL + postId;

        Boolean isLiked = stringRedisTemplate.opsForSet().isMember(likeKey, userId.toString());
        if (Boolean.TRUE.equals(isLiked)) {
            throw new RuntimeException("已经点赞过");
        }

        // Set 天然幂等：重复 add 不会重复计数
        stringRedisTemplate.opsForSet().add(likeKey, userId.toString());
        // 计数用原子递增，不做 read-modify-write，天然并发安全
        stringRedisTemplate.opsForValue().increment(countKey);
        stringRedisTemplate.expire(countKey, COUNT_TTL_DAYS, TimeUnit.DAYS);
        stringRedisTemplate.opsForZSet().incrementScore("post:like:rank", postId.toString(), 1);

        LikeNotify likeNotify = new LikeNotify();
        likeNotify.setPostId(postId);
        likeNotify.setUserId(userId);

        try {
            // 带上 messageId，消费端用它做幂等
            rabbitTemplate.convertAndSend(NOTIFICATION_EXCHANGE_LIKE, null, likeNotify, message -> {
                message.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                return message;
            });
        } catch (AmqpException e) {
            log.warn("RabbitMQ 不可用，点赞记录改为直接落库: {}", e.getMessage());
            saveLikeLocally(postId, currentUser);
        }
    }

    /**
     * 取消点赞：Set 移除 → 计数 -1（下限 0）→ 删数据库记录
     */
    public void unlikePost(Long postId) {
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Long userId = currentUser.getUserId();
        String likeKey = RedisConstants.POST_LIKE_KEY + postId;
        String countKey = RedisConstants.COUNT_HIT_TTL + postId;

        stringRedisTemplate.opsForSet().remove(likeKey, userId.toString());

        Long remaining = stringRedisTemplate.opsForValue().decrement(countKey);
        if (remaining != null && remaining < 0) {
            stringRedisTemplate.opsForValue().set(countKey, "0");
        }
        stringRedisTemplate.opsForZSet().incrementScore("post:like:rank", postId.toString(), -1);

        LambdaQueryWrapper<PostLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PostLike::getPostId, postId);
        queryWrapper.eq(PostLike::getUserId, userId);
        postLikeMapper.delete(queryWrapper);
    }

    /**
     * 点赞数：优先读 Redis 计数；计数不存在（Redis 被清/过期）时回落数据库并回填
     */
    public Long getPostLikeCount(Long postId) {
        if (postId == null) {
            return 0L;
        }
        String countKey = RedisConstants.COUNT_HIT_TTL + postId;
        String value = stringRedisTemplate.opsForValue().get(countKey);
        if (value != null) {
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException ignored) {
                // 脏数据，走下面回落
            }
        }
        Long dbCount = postLikeMapper.selectNumByPostId(postId);
        long count = dbCount == null ? 0L : dbCount;
        stringRedisTemplate.opsForValue().set(countKey, String.valueOf(count), COUNT_TTL_DAYS, TimeUnit.DAYS);
        return count;
    }

    /**
     * 检查是否已点赞
     */
    public Boolean isLiked(Long postId) {
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        Long userId = currentUser.getUserId();
        String likeKey = RedisConstants.POST_LIKE_KEY + postId;
        return stringRedisTemplate.opsForSet().isMember(likeKey, userId.toString());
    }

    // ==================== 私有方法 ====================

    /** RabbitMQ 不可用时的兜底：点赞记录 + 作者通知直接写库 */
    private void saveLikeLocally(Long postId, UserDto currentUser) {
        try {
            Long userId = currentUser.getUserId();
            LambdaQueryWrapper<PostLike> query = new LambdaQueryWrapper<>();
            query.eq(PostLike::getPostId, postId).eq(PostLike::getUserId, userId);
            if (postLikeMapper.selectCount(query) > 0) {
                return;
            }
            PostLike postLike = new PostLike();
            postLike.setPostId(postId);
            postLike.setUserId(userId);
            postLike.setCreatedAt(LocalDateTime.now());
            postLikeMapper.insert(postLike);

            Long authorId = postMapper.selectUserIdByPostId(postId);
            if (authorId == null || Objects.equals(authorId, userId)) {
                return;
            }
            Notification notification = new Notification();
            notification.setUserId(authorId);
            notification.setPostId(postId);
            notification.setType("LIKE_POST");
            notification.setContent("用户" + currentUser.getUsername() + "点赞了你的帖子!");
            notification.setIsRead(0);
            notification.setCreatedAt(LocalDateTime.now());
            notificationMapper.insert(notification);
        } catch (Exception ex) {
            log.warn("点赞记录落库失败: {}", ex.getMessage());
        }
    }
}
