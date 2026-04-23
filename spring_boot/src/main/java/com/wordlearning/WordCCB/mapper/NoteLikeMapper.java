package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.NoteLike;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

/**
 * 笔记点赞Mapper接口
 */
public interface NoteLikeMapper extends BaseMapper<NoteLike> {
    
    /**
     * 根据笔记ID获取点赞数
     * @param noteId 笔记ID
     * @return 点赞数量
     */
    @Select("SELECT COUNT(*) FROM note_like WHERE note_id = #{noteId}")
    Integer getNoteLikeCount(@Param("noteId") Long noteId);
    
    /**
     * 检查用户是否点赞过该笔记
     * @param noteId 笔记ID
     * @param userId 用户ID
     * @return 存在记录返回1，否则返回null
     */
    @Select("SELECT COUNT(*) FROM note_like WHERE note_id = #{noteId} AND user_id = #{userId}")
    Integer existsByNoteIdAndUserId(@Param("noteId") Long noteId, @Param("userId") String userId);
    
    /**
     * 删除指定用户对指定笔记的点赞
     * @param noteId 笔记ID
     * @param userId 用户ID
     * @return 删除的记录数
     */
    @Delete("DELETE FROM note_like WHERE note_id = #{noteId} AND user_id = #{userId}")
    Integer deleteByNoteIdAndUserId(@Param("noteId") Long noteId, @Param("userId") String userId);
    
    /**
     * 批量删除某条笔记的所有点赞记录
     * 用于删除笔记时级联删除相关的点赞记录
     * @param noteId 笔记ID
     * @return 影响行数
     */
    @Delete("DELETE FROM note_like WHERE note_id = #{noteId}")
    Integer deleteByNoteId(@Param("noteId") Long noteId);
}
