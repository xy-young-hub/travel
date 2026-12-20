package com.resterant.travel.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.comment.Dto.CommentDto;
import com.resterant.travel.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评论 Mapper
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    @Select("SELECT * FROM comment WHERE post_id = #{id}")
    List<Comment> selectCommentsByPostId(Long id);

    @Select("SELECT * FROM comment WHERE user_id = #{userId}")
    List<Comment> selectCommentsByUserId(Long userId);

    @Select("SELECT content  FROM comment WHERE post_id = #{id}")
    List<String> selectContentsByPostId(Long id);

    @Select("SELECT COUNT(*) FROM comment WHERE post_id = #{postId}")
    long countByPostId(Long postId);
}
