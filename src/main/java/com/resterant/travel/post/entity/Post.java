
package com.resterant.travel.post.entity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("post")
public class Post
{
    @TableId(value = "id", type = IdType.AUTO)
    private Long postId;

    /** 来源对话ID */
    @TableField("chat_id")
    private Long chatId;

    @TableField("user_id")
    private Long userId;

    @TableField("travel_destination")
    private String travelDestination;

    @TableField("post_content")
    private String postContent;

    @TableField("ai_content")
    private String aiContent;

    @TableField("people_money")
    private BigDecimal peopleMoney;


    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;



}
