package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.CommentLike;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

/**
 * 评论点赞Mapper接口
 */
public interface CommentLikeMapper extends BaseMapper<CommentLike> {

    /**
     * 获取评论的点赞总数
     * @param commentId 评论ID
     * @return 点赞总数
     */
    @Select("SELECT COUNT(*) FROM comment_like WHERE comment_id = #{commentId}")
    Integer getCommentLikeCount(@Param("commentId") Long commentId);

    /**
     * 检查用户是否已点赞评论
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 存在则返回1，否则返回0
     */
    @Select("SELECT COUNT(*) FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    Integer existsByCommentIdAndUserId(@Param("commentId") Long commentId, @Param("userId") Long userId);

    /**
     * 取消点赞
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    Integer deleteByCommentIdAndUserId(@Param("commentId") Long commentId, @Param("userId") Long userId);
    
    /**
     * 批量删除某条评论的所有点赞记录
     * 用于删除评论时级联删除相关的点赞记录
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId}")
    Integer deleteByCommentId(@Param("commentId") Long commentId);
    
    /**
     * 检查用户是否已点赞评论（字符串用户ID）
     * @param commentId 评论ID
     * @param userId 用户ID（字符串格式）
     * @return 存在则返回1，否则返回0
     */
    @Select("SELECT COUNT(*) FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    Integer existsByCommentIdAndUserIdStr(@Param("commentId") Long commentId, @Param("userId") String userId);

    /**
     * 取消点赞（字符串用户ID）
     * @param commentId 评论ID
     * @param userId 用户ID（字符串格式）
     * @return 影响行数
     */
    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    Integer deleteByCommentIdAndUserIdStr(@Param("commentId") Long commentId, @Param("userId") String userId);
}
