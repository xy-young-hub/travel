package com.resterant.travel.TravelMQ.RabbitLike;


import com.resterant.travel.TravelMQ.config.DeadLetterSender;
import com.resterant.travel.TravelMQ.config.MqIdempotent;
import com.resterant.travel.like.entity.LikeNotify;
import com.resterant.travel.like.entity.PostLike;
import com.resterant.travel.like.mapper.PostLikeMapper;
import com.resterant.travel.notification.entity.Notification;
import com.resterant.travel.notification.mapper.NotificationMapper;
import com.resterant.travel.post.mapper.PostMapper;
import com.resterant.travel.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.resterant.travel.utils.RabbitMQConstants.DB_QUEUE;
import static com.resterant.travel.utils.RabbitMQConstants.NOTIFY_LIKE_QUEUE;


@Component
public class RabbitLikeService {

    private static final Logger log = LoggerFactory.getLogger(RabbitLikeService.class);

    private final PostLikeMapper postLikeMapper;
    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;
    private final PostMapper postMapper;
    private final MqIdempotent idempotent;
    private final DeadLetterSender deadLetterSender;

    public RabbitLikeService(PostLikeMapper postLikeMapper, PostMapper postMapper, UserMapper userMapper,
                             NotificationMapper notificationMapper, MqIdempotent idempotent,
                             DeadLetterSender deadLetterSender) {
        this.postLikeMapper = postLikeMapper;
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.notificationMapper = notificationMapper;
        this.idempotent = idempotent;
        this.deadLetterSender = deadLetterSender;
    }

    /** 点赞落库：唯一键 (post_id,user_id) + 消费幂等表 双保险 */
    @RabbitListener(queues = DB_QUEUE)
    public void ListenLike(LikeNotify likeNotify, Message message) {
        if (!idempotent.tryConsume(messageId(message), "like-db")) {
            return;
        }
        try {
            PostLike postLike = new PostLike();
            postLike.setPostId(likeNotify.getPostId());
            postLike.setUserId(likeNotify.getUserId());
            postLikeMapper.insert(postLike);
        } catch (DuplicateKeyException e) {
            log.info("点赞记录已存在（唯一键去重）postId={} userId={}",
                    likeNotify.getPostId(), likeNotify.getUserId());
        } catch (Exception e) {
            log.error("点赞落库失败，转入死信: {}", e.getMessage());
            deadLetterSender.send(likeNotify);
        }
    }

    /** 点赞通知：失败同样转死信，不再无限重投 */
    @RabbitListener(queues = NOTIFY_LIKE_QUEUE)
    public void ListenNotify(LikeNotify likeNotify, Message message) {
        if (!idempotent.tryConsume(messageId(message), "like-notify")) {
            return;
        }
        try {
            Notification notification = new Notification();
            notification.setPostId(likeNotify.getPostId());
            notification.setUserId(postMapper.selectUserIdByPostId(likeNotify.getPostId()));
            notification.setType("LIKE_POST");
            String username = userMapper.selectById(likeNotify.getUserId()).getUsername();
            notification.setContent("用户" + username + "点赞了你的帖子!");
            notification.setIsRead(0);
            notification.setCreatedAt(LocalDateTime.now());
            notificationMapper.insert(notification);
        } catch (Exception e) {
            log.error("点赞通知失败，转入死信: {}", e.getMessage());
            deadLetterSender.send(likeNotify);
        }
    }

    private String messageId(Message message) {
        return message.getMessageProperties() == null ? null : message.getMessageProperties().getMessageId();
    }
}
