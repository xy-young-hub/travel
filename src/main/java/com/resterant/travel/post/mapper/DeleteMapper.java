package com.resterant.travel.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.post.entity.IsDeleted;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DeleteMapper extends BaseMapper<IsDeleted> {

    /**
     * 按帖子 ID 查删除标记（同一个帖子可能插了多条，取最新一条）
     * 注意：不能直接用 selectById(postId)，is_deleted 的主键是自增 id，不是 post_id
     */
    @Select("SELECT * FROM is_deleted WHERE post_id = #{postId} ORDER BY id DESC LIMIT 1")
    IsDeleted selectByPostId(Long postId);
}
