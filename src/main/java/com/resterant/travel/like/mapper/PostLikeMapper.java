package com.resterant.travel.like.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.like.entity.PostLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 帖子点赞 Mapper
 */
@Mapper
public interface PostLikeMapper extends BaseMapper<PostLike> {

    @Select("SELECT COUNT(*) FROM post_like WHERE post_id = #{postId}")
    Long selectNumByPostId(Long id);

    @Select("SELECT post_id FROM post_like GROUP BY post_id ORDER BY COUNT(*) DESC LIMIT 10")
    List<Long> selectHotPostByLikeCounts();
}
