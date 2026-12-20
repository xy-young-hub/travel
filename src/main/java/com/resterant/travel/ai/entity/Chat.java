package com.resterant.travel.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("chat")
public class Chat
{
    @TableId(value = "chat_id", type = IdType.AUTO)
    private Long chatId;

    @TableField("user_id")
    private Long userId;

    @TableField("thread_id")
    private String threadId;


    /** 旅游预算（元），来自 agent 返回的 user_money */
    @TableField("user_money")
    private BigDecimal userMoney;

    @TableField("is_interrupt")
    private Boolean interrupt;

    @TableField("user_site")
    private String travelDestination;

    @TableField ("answer")
    private String answer;


    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
