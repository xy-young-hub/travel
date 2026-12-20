package com.resterant.travel.notification.service;

import com.resterant.travel.notification.Dto.NotificationDto;
import com.resterant.travel.notification.entity.Notification;
import com.resterant.travel.notification.mapper.NotificationMapper;
import com.resterant.travel.user.Dto.UserDto;
import com.resterant.travel.utils.UserContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {
    NotificationMapper notificationMapper;

    public NotificationService(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    public List<NotificationDto> SearchForUnReadNotifications() {
        UserDto user = UserContext.getCurrentUser();
        List<Notification> list = notificationMapper.findUnReadNotificationById(user.getUserId());
        notificationMapper.updateNotificationReadStatus(user.getUserId());
        return convertList(list);
    }

    public List<NotificationDto> SearchForAllNotifications() {
        UserDto user = UserContext.getCurrentUser();
        Long userId = user.getUserId();
        List<Notification> list = notificationMapper.findNotificationById(userId);
        return convertList(list);
    }

    /** 未读通知数量（只读，不会把消息标记成已读） */
    public long countUnread() {
        Long userId = requireUserId();
        return notificationMapper.countUnread(userId);
    }

    /** 全部标记为已读 */
    public void markAllRead() {
        Long userId = requireUserId();
        notificationMapper.markAllRead(userId);
    }

    /** 单条标记为已读 */
    public void markRead(Long id) {
        Long userId = requireUserId();
        notificationMapper.markRead(id, userId);
    }

    private Long requireUserId() {
        UserDto user = UserContext.getCurrentUser();
        if (user == null) {
            throw new IllegalStateException("请先登录");
        }
        return user.getUserId();
    }

    private List<NotificationDto> convertList(List<Notification> list) {
        List<NotificationDto> result = new ArrayList<>();
        if (list == null) {
            return result;
        }
        for (Notification n : list) {
            NotificationDto dto = new NotificationDto();
            dto.setId(n.getId());
            dto.setUserId(n.getUserId());
            dto.setPostId(n.getPostId());
            dto.setType(n.getType());
            dto.setContent(n.getContent());
            dto.setIsRead(n.getIsRead());
            dto.setCreatedAt(n.getCreatedAt());
            result.add(dto);
        }
        return result;
    }
}
