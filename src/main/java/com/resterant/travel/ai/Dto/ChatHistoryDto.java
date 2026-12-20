package com.resterant.travel.ai.Dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会话历史。
 * 这个类有两个身份：
 *   1) 反序列化 agent（Python）返回的 JSON —— 那边是 snake_case（thread_id）
 *   2) 序列化给前端 —— 这边统一 camelCase（threadId）
 * 所以用 @JsonAlias 只做「入参兼容」，不改变输出字段名。
 */
@Data
public class ChatHistoryDto {

    @JsonAlias("thread_id")
    private String threadId;

    private List<ChatMessageDto> messages;

    /** true = 老会话没有流水账，只有检查点里的 AI 回复，用户提问缺失 */
    private Boolean partial;

    private String site;

    private BigDecimal money;

    private Integer num;

    private Integer days;

    /** true = 该会话还停在追问状态（有待补充的信息） */
    private Boolean pending;
}
