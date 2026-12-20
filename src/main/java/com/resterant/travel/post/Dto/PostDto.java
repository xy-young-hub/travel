package com.resterant.travel.post.Dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDto {

    private Long id;

    /** 来源对话 ID（前端发布/跳转用） */
    private Long chatId;

    private Long userId;

    /** 作者用户名（信息流展示，避免前端再逐条查用户） */
    private String userName;

    private String travelDestination;

    private String postContent;

    /** AI 生成的内容（对应 post.ai_content） */
    private String aiContent;

    /** 人数/预算等描述（对应 post.people_money） */
    private BigDecimal peopleMoney;

    private Long likeCount;

    /** 当前登录用户是否已点赞（未登录为 false） */
    private Boolean liked;

    /** 评论数 */
    private Long commentCount;

    /** 评论内容列表（仅在帖子详情接口返回，避免列表 N+1） */
    private List<String> comments;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
