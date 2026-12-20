package com.resterant.travel.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.ai.Dto.ThreadSummaryDto;
import com.resterant.travel.ai.entity.ThreadId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ThreadMapper extends BaseMapper<ThreadId> {
    @Select("SELECT user_id FROM thread_id WHERE thread_id = #{threadId}")
    Long selectByThreadId(String threadId);

    /**
     * 我的会话列表：以 thread_id 表为基准，左关联统计 chat 的轮数/最后时间/目的地。
     * 用子查询而不是 JOIN + GROUP BY，避免 user_site 被聚合打乱。
     */
    @Select("SELECT t.thread_id AS thread_id, " +
            "  (SELECT COUNT(*) FROM chat c WHERE c.thread_id = t.thread_id) AS rounds, " +
            "  (SELECT MAX(c.created_at) FROM chat c WHERE c.thread_id = t.thread_id) AS last_at, " +
            "  (SELECT c.user_site FROM chat c WHERE c.thread_id = t.thread_id AND c.user_site IS NOT NULL " +
            "     ORDER BY c.chat_id DESC LIMIT 1) AS site " +
            "FROM thread_id t WHERE t.user_id = #{userId} " +
            "ORDER BY last_at DESC")
    List<ThreadSummaryDto> selectMyThreads(@Param("userId") Long userId);
}
