package com.resterant.travel.ai.Dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 我的一个历史会话（列表项）
 * 注意：这是直接返回给前端的，字段名保持 camelCase（前端按 threadId / lastAt 取）。
 */
@Data
public class ThreadSummaryDto {

    private String threadId;

    /** 轮数（chat 表里该 thread 的记录条数） */
    private Long rounds;

    /** 最后活动时间 */
    private LocalDateTime lastAt;

    /** 目的地 */
    private String site;
}
