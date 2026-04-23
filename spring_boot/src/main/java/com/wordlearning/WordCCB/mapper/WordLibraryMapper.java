package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.WordLibrary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 词库Mapper接口
 */
@Mapper
public interface WordLibraryMapper extends BaseMapper<WordLibrary> {

    /**
     * 根据词库ID查询词库中的所有单词ID
     * @param libraryId 词库ID
     * @return 单词ID列表
     */
    List<Integer> selectWordIdsByLibraryId(@Param("libraryId") Long libraryId);

    /**
     * 查询用户在指定词库中已学习的单词数量
     * @param userId 用户ID
     * @param libraryId 词库ID
     * @return 已学习单词数量
     */
    int selectLearnedCountByUserAndLibrary(@Param("userId") String userId, @Param("libraryId") Long libraryId);

    /**
     * 查询用户在指定词库中未学习的单词ID列表
     * @param userId 用户ID
     * @param libraryId 词库ID
     * @param limit 查询数量限制
     * @return 未学习的单词ID列表
     */
    List<Integer> selectUnlearnedWordIds(@Param("userId") String userId, @Param("libraryId") Long libraryId, @Param("limit") int limit);

    /**
     * 根据词库ID和单词ID删除词库中的单词
     * @param libraryId 词库ID
     * @param wordId 单词ID
     * @return 删除结果
     */
    int deleteByLibraryAndWord(@Param("libraryId") Long libraryId, @Param("wordId") Integer wordId);
    
    /**
     * 插入词库单词关联记录
     * @param creatorId 创建者ID
     * @param libraryId 词库ID
     * @param wordId 单词ID
     * @return 插入结果
     */
    int insertWordToLibrary(@Param("creatorId") String creatorId, @Param("libraryId") Long libraryId, @Param("wordId") Integer wordId);
    
    /**
     * 根据词库ID删除所有单词关联
     * @param libraryId 词库ID
     * @return 删除结果
     */
    int deleteByLibraryId(@Param("libraryId") Long libraryId);
}