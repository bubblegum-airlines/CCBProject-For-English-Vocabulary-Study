package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.LibraryComment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 词库评论Mapper接口
 */
public interface LibraryCommentMapper extends BaseMapper<LibraryComment> {

    /**
     * 获取词库的所有评论
     * @param libraryId 词库ID
     * @return 评论列表
     */
    List<LibraryComment> getCommentsByLibraryId(@Param("libraryId") String libraryId);

    /**
     * 获取词库评论总数
     * @param libraryId 词库ID
     * @return 评论总数
     */
    Integer getCommentCountByLibraryId(@Param("libraryId") String libraryId);

    /**
     * 获取热门评论（按点赞数排序）
     * @param libraryId 词库ID
     * @param limit 限制条数
     * @return 热门评论列表
     */
    List<LibraryComment> getHotComments(@Param("libraryId") String libraryId, @Param("limit") Integer limit);

    /**
     * 获取用户是否点赞了某个评论
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 1表示已点赞，0表示未点赞
     */
    Integer isCommentLikedByUser(@Param("commentId") Long commentId, @Param("userId") Long userId);
}
