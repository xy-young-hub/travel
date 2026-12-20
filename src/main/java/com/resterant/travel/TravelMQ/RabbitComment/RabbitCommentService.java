package com.resterant.travel.TravelMQ.RabbitComment;


import com.resterant.travel.TravelMQ.config.DeadLetterSender;
import com.resterant.travel.TravelMQ.config.MqIdempotent;
import com.resterant.travel.comment.Dto.CommentNotify;
import com.resterant.travel.notification.entity.Notification;
import com.resterant.travel.notification.mapper.NotificationMapper;
import com.resterant.travel.post.mapper.PostMapper;
import com.resterant.travel.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.resterant.travel.utils.RabbitMQConstants.NOTIFY_COMMENT_QUEUE;


@Component
public class RabbitCommentService {

    private static final Logger log = LoggerFactory.getLogger(RabbitCommentService.class);

    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;
    private final PostMapper postMapper;
    private final MqIdempotent idempotent;
    private final DeadLetterSender deadLetterSender;

    RabbitCommentService(UserMapper userMapper, NotificationMapper notificationMapper, PostMapper postMapper,
                         MqIdempotent idempotent, DeadLetterSender deadLetterSender) {
        this.userMapper = userMapper;
        this.notificationMapper = notificationMapper;
        this.postMapper = postMapper;
        this.idempotent = idempotent;
        this.deadLetterSender = deadLetterSender;
    }

    @RabbitListener(queues = NOTIFY_COMMENT_QUEUE)
    public void receiveMessage(CommentNotify commentNotify, Message message) {
        String messageId = message.getMessageProperties() == null
                ? null : message.getMessageProperties().getMessageId();
        if (!idempotent.tryConsume(messageId, "comment-notify")) {
            return;
        }
        try {
            Notification notification = new Notification();
            notification.setPostId(commentNotify.getPostId());
            notification.setIsRead(0);
            notification.setType("COMMENT_POST");
            String username = userMapper.selectById(commentNotify.getUserId()).getUsername();
            Long authorId = postMapper.selectById(commentNotify.getPostId()).getUserId();
            notification.setUserId(authorId);
            notification.setCreatedAt(LocalDateTime.now());
            notification.setContent("用户" + username + "评论了你的帖子");
            notificationMapper.insert(notification);
        } catch (Exception e) {
            log.error("评论通知失败，转入死信: {}", e.getMessage());
            deadLetterSender.send(commentNotify);
        }
    }
}
