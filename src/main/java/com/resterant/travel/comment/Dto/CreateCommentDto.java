package com.resterant.travel.comment.Dto;

import lombok.Data;

/**
 * 创建评论请求 DTO
 */
@Data
public class CreateCommentDto {
    
    private Long postId;
    
    private String content;


}
