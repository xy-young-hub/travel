package com.resterant.travel.comment.service;

import com.resterant.travel.comment.Dto.CommentDto;
import com.resterant.travel.comment.Dto.CommentNotify;
import com.resterant.travel.comment.Dto.CreateCommentDto;
import com.resterant.travel.comment.entity.Comment;
import com.resterant.travel.comment.mapper.CommentMapper;
import com.resterant.travel.notification.entity.Notification;
import com.resterant.travel.notification.mapper.NotificationMapper;
import com.resterant.travel.post.mapper.PostMapper;
import com.resterant.travel.user.Dto.UserDto;
import com.resterant.travel.user.entity.User;
import com.resterant.travel.user.mapper.UserMapper;
import com.resterant.travel.utils.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.resterant.travel.utils.RabbitMQConstants.NOTIFICATION_EXCHANGE_COMMENT;

/**
 * 评论服务
 */
@Service
public class CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final RabbitTemplate rabbitTemplate;
    private final NotificationMapper notificationMapper;

    public CommentService(CommentMapper commentMapper,
                          UserMapper userMapper,
                          PostMapper postMapper,
                          RabbitTemplate rabbitTemplate,
                          NotificationMapper notificationMapper) {
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.notificationMapper = notificationMapper;
    }

    /**
     * 创建评论
     */
    public void createComment(CreateCommentDto dto) {
        // 1. 获取当前登录用户
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }
        if (dto.getPostId() == null) {
            throw new RuntimeException("帖子ID不能为空");
        }
        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }

        // 2. 创建评论
        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(currentUser.getUserId());
        comment.setContent(dto.getContent().trim());
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);

        CommentNotify commentNotify = new CommentNotify();
        commentNotify.setUserId(currentUser.getUserId());
        commentNotify.setPostId(dto.getPostId());

        // 3. 发送通知到交换机，交换机再发送给绑定的消息队列
        //    RabbitMQ 没启动时不能让评论失败，退化为直接落库
        try {
            rabbitTemplate.convertAndSend(NOTIFICATION_EXCHANGE_COMMENT, null, commentNotify);
        } catch (AmqpException e) {
            log.warn("RabbitMQ 不可用，评论通知改为直接落库: {}", e.getMessage());
            saveNotificationLocally(dto.getPostId(), currentUser);
        }
    }

    /**
     * 获取帖子的评论列表
     */
    public List<CommentDto> getCommentsByPostId(Long postId) {
        List<Comment> list = commentMapper.selectCommentsByPostId(postId);
        return convertList(list);
    }

    /**
     * 删除评论
     */
    public void deleteComment(Long commentId) {
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        // 只能删除自己的评论
        if (!comment.getUserId().equals(currentUser.getUserId())) {
            throw new RuntimeException("无权删除他人评论");
        }

        commentMapper.deleteById(commentId);
    }

    public List<CommentDto> getCommentsByUserId() {
        Long userId = UserContext.getCurrentUser().getUserId();
        List<Comment> list = commentMapper.selectCommentsByUserId(userId);
        return convertList(list);
    }

    // ==================== 私有方法 ====================

    /** RabbitMQ 不可用时的兜底：直接给帖子作者插一条通知 */
    private void saveNotificationLocally(Long postId, UserDto currentUser) {
        try {
            Long authorId = postMapper.selectUserIdByPostId(postId);
            if (authorId == null || Objects.equals(authorId, currentUser.getUserId())) {
                return;
            }
            Notification notification = new Notification();
            notification.setUserId(authorId);
            notification.setPostId(postId);
            notification.setType("COMMENT");
            notification.setContent("用户" + currentUser.getUsername() + "评论了你的帖子");
            notification.setIsRead(0);
            notification.setCreatedAt(LocalDateTime.now());
            notificationMapper.insert(notification);
        } catch (Exception ex) {
            log.warn("评论通知落库失败: {}", ex.getMessage());
        }
    }

    /** 实体转 DTO，并批量补齐用户名 */
    private List<CommentDto> convertList(List<Comment> list) {
        List<CommentDto> result = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        Map<Long, String> names = new HashMap<>();
        List<Long> ids = list.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (!ids.isEmpty()) {
            for (User user : userMapper.selectBatchIds(ids)) {
                names.put(user.getUserId(), user.getUsername());
            }
        }
        for (Comment comment : list) {
            CommentDto dto = new CommentDto();
            dto.setId(comment.getId());
            dto.setContent(comment.getContent());
            dto.setPostId(comment.getPostId());
            dto.setUserId(comment.getUserId());
            dto.setUserName(names.get(comment.getUserId()));
            dto.setCreatedAt(comment.getCreatedAt());
            result.add(dto);
        }
        return result;
    }
}
