package com.resterant.travel.ai.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("thread_id")
public class ThreadId
{
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("thread_id")
    private String threadId;

    @TableField("user_id")
    private Long userId;

}
