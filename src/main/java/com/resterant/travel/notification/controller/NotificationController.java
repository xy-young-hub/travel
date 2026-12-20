package com.resterant.travel.notification.controller;

import com.resterant.travel.commen.response.Result;
import com.resterant.travel.notification.Dto.NotificationDto;
import com.resterant.travel.notification.service.NotificationService;
import com.resterant.travel.user.Dto.UserDto;
import com.resterant.travel.utils.UserContext;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * 获取当前用户的未读通知列表（注意：该接口会把通知标记为已读）
     * GET /notification/unread
     */
    @GetMapping("/unread")
    public Result<List<NotificationDto>> getNotifications() {
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return Result.fail("请先登录");
        }
        return Result.success(notificationService.SearchForUnReadNotifications());
    }

    /**
     * 获取当前用户的全部通知列表
     * GET /notification/all
     */
    @GetMapping("/all")
    public Result<List<NotificationDto>> getAllNotifications() {
        UserDto currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return Result.fail("请先登录");
        }
        return Result.success(notificationService.SearchForAllNotifications());
    }

    /**
     * 未读通知数量（只读，供前端红点使用）
     * GET /notification/count
     */
    @GetMapping("/count")
    public Result<Long> countUnread() {
        return Result.success(notificationService.countUnread());
    }

    /**
     * 全部标记为已读
     * PUT /notification/readAll
     */
    @PutMapping("/readAll")
    public Result<Void> readAll() {
        notificationService.markAllRead();
        return Result.success();
    }

    /**
     * 单条标记为已读
     * PUT /notification/read/{id}
     */
    @PutMapping("/read/{id}")
    public Result<Void> readOne(@PathVariable Long id) {
        notificationService.markRead(id);
        return Result.success();
    }
}
