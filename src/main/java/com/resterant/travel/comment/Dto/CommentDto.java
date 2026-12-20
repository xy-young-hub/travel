package com.resterant.travel.comment.Dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论 DTO
 */
@Data
public class CommentDto {

    private Long id;

    private Long postId;

    private Long userId;

    /** 评论人用户名（前端展示用） */
    private String userName;

    private String content;

    private LocalDateTime createdAt;

}
