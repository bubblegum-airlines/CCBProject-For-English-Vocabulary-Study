package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.LearningNote;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 学习笔记Mapper接口
 */
public interface LearningNoteMapper extends BaseMapper<LearningNote> {

    /**
     * 根据词库ID获取学习笔记列表（带分页）
     * @param libraryId 词库ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 学习笔记列表
     */
    List<LearningNote> getNotesByLibraryId(@Param("libraryId") Long libraryId, @Param("offset") Integer offset, @Param("limit") Integer limit);

    /**
     * 获取词库学习笔记总数
     * @param libraryId 词库ID
     * @return 笔记总数
     */
    Integer getNoteCountByLibraryId(@Param("libraryId") Long libraryId);

    /**
     * 获取热门学习笔记（按点赞数排序）
     * @param libraryId 词库ID
     * @param limit 限制条数
     * @return 热门笔记列表
     */
    List<LearningNote> getHotNotes(@Param("libraryId") Long libraryId, @Param("limit") Integer limit);

    /**
     * 获取用户是否点赞了某个笔记
     * @param noteId 笔记ID
     * @param userId 用户ID
     * @return 1表示已点赞，0表示未点赞
     */
    Integer isNoteLikedByUser(@Param("noteId") Long noteId, @Param("userId") String userId);

    /**
     * 根据用户ID获取学习笔记列表
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 学习笔记列表
     */
    List<LearningNote> getNotesByUserId(@Param("userId") String userId, @Param("offset") Integer offset, @Param("limit") Integer limit);

    /**
     * 增加学习笔记浏览量
     * @param noteId 笔记ID
     * @return 影响行数
     */
    Integer incrementViewCount(@Param("noteId") Long noteId);
}
