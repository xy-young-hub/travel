package com.resterant.travel.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 通知 Mapper
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
    @Select("SELECT * FROM notification WHERE user_id = #{id} AND is_read = 0")
    List<Notification> findUnReadNotificationById(Long id);

    @Update("UPDATE notification SET is_read = 1 WHERE user_id = #{id}")
    void updateNotificationReadStatus(Long id);

    @Select("SELECT * FROM notification WHERE user_id = #{id}")
    List<Notification> findNotificationById(Long id);

    /** 未读通知数量（不产生副作用，供前端红点使用） */
    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0")
    long countUnread(@Param("userId") Long userId);

    /** 全部标记为已读 */
    @Update("UPDATE notification SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    int markAllRead(@Param("userId") Long userId);

    /** 单条标记已读（只能操作自己的通知） */
    @Update("UPDATE notification SET is_read = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markRead(@Param("id") Long id, @Param("userId") Long userId);
}
