package com.resterant.travel.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体
 */
@Data
@TableName("notification")
public class Notification {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId;

    @TableField("type")
    private String type; // LIKE_POST, LIKE_COMMENT, COMMENT, REPLY
    
    @TableField("post_id")
    private Long postId;

    @TableField("content")
    private String content;
    
    @TableField("is_read")
    private Integer isRead;
    
    @TableField("created_at")
    private LocalDateTime createdAt;

}
