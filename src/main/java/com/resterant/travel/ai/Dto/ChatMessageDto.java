package com.resterant.travel.ai.Dto;

import lombok.Data;

/**
 * 一条历史消息（user / assistant）
 */
@Data
public class ChatMessageDto {

    private String role;

    private String content;

    /** 写入时间（老会话从检查点兜底时可能为 null） */
    private String at;
}
