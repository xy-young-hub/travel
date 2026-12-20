package com.resterant.travel.notification.Dto;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationDto {

    private Long id;

    private Long userId;

    private Long postId;

    /** 通知类型：LIKE_POST / COMMENT / REPLY */
    private String type;

    private String content;

    private Integer isRead;

    private LocalDateTime createdAt;
}
