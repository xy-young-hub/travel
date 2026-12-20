package com.resterant.travel.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostMapper extends BaseMapper<Post>
{

    /**
     * 显式列别名：实体属性叫 postId，数据库列叫 id，
     * 直接写 SELECT p.* 时 MyBatis 自动映射找不到 postId，帖子 id 会变成 null。
     */
    String COLUMNS = "p.id AS post_id, p.chat_id, p.user_id, p.travel_destination, "
            + "p.post_content, p.ai_content, p.people_money, p.created_at, p.updated_at";

    /** 过滤掉被软删除的帖子（is_deleted 里标记为 1 的） */
    String VISIBLE = " NOT EXISTS (SELECT 1 FROM is_deleted d WHERE d.post_id = p.id AND d.is_deleted = 1) ";

    @Select("SELECT * FROM post WHERE  travel_destination like CONCAT('%',#{address},'%')")
    List<Post> selectPostByAddress(String address);

    @Select("SELECT user_id FROM post WHERE id = #{id}")
    Long selectUserIdByPostId(Long id);

    // ================= 信息流分页（手动 LIMIT/OFFSET，无需分页插件） =================

    /** 最新：按发布时间倒序 */
    @Select("SELECT " + COLUMNS + " FROM post p WHERE " + VISIBLE +
            " ORDER BY p.created_at DESC, p.id DESC LIMIT #{size} OFFSET #{offset}")
    List<Post> selectPageLatest(@Param("size") int size, @Param("offset") int offset);

    /** 最热：按 post_like 的点赞数倒序 */
    @Select("SELECT " + COLUMNS + " FROM post p WHERE " + VISIBLE +
            " ORDER BY (SELECT COUNT(*) FROM post_like l WHERE l.post_id = p.id) DESC, p.created_at DESC" +
            " LIMIT #{size} OFFSET #{offset}")
    List<Post> selectPageHot(@Param("size") int size, @Param("offset") int offset);

    /** 某个用户的帖子 */
    @Select("SELECT " + COLUMNS + " FROM post p WHERE p.user_id = #{userId} AND " + VISIBLE +
            " ORDER BY p.created_at DESC, p.id DESC LIMIT #{size} OFFSET #{offset}")
    List<Post> selectPageByUserId(@Param("userId") Long userId,
                                  @Param("size") int size,
                                  @Param("offset") int offset);

    /** 按目的地搜索（分页） */
    @Select("SELECT " + COLUMNS + " FROM post p WHERE p.travel_destination LIKE CONCAT('%',#{address},'%') AND " + VISIBLE +
            " ORDER BY p.created_at DESC, p.id DESC LIMIT #{size} OFFSET #{offset}")
    List<Post> selectPageByAddress(@Param("address") String address,
                                   @Param("size") int size,
                                   @Param("offset") int offset);

    @Select("SELECT COUNT(*) FROM post p WHERE " + VISIBLE)
    long countVisible();

    @Select("SELECT COUNT(*) FROM post p WHERE p.user_id = #{userId} AND " + VISIBLE)
    long countByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM post p WHERE p.travel_destination LIKE CONCAT('%',#{address},'%') AND " + VISIBLE)
    long countByAddress(@Param("address") String address);

}
