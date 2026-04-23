package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordExample;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 单词Mapper（对应stardict表）
 */
@Mapper
public interface WordMapper extends BaseMapper<Word> {
    
    /**
     * 根据单词ID列表查询单词
     * @param wordIds 单词ID列表
     * @return 单词列表
     */
    List<Word> selectByWordIds(@Param("wordIds") List<Integer> wordIds);
    
    /**
     * 根据词库ID查询单词
     * @param libraryId 词库ID
     * @param limit 查询数量限制，-1表示不限制
     * @return 单词列表
     */
    List<Word> selectByLibraryId(@Param("libraryId") Long libraryId, @Param("limit") int limit);
    
    /**
     * 根据词库ID和用户ID查询未学习的单词
     * @param libraryId 词库ID
     * @param userId 用户ID
     * @param limit 查询数量限制
     * @return 未学习的单词列表
     */
    List<Word> selectUnlearnedWordsByLibrary(@Param("libraryId") Long libraryId, 
                                          @Param("userId") String userId, 
                                          @Param("limit") int limit);
    
    /**
     * 根据词频查询单词（用于新词推荐）
     * @param libraryId 词库ID
     * @param limit 查询数量限制
     * @return 单词列表
     */
    List<Word> selectWordsByFrequency(@Param("libraryId") Long libraryId, @Param("limit") int limit);
    
    /**
     * 批量查询单词信息
     * @param words 单词列表
     * @return 单词信息列表
     */
    List<Word> selectByWords(@Param("words") List<String> words);
    
    /**
     * 根据单词拼写查询单词
     * @param word 单词拼写
     * @return 单词详情
     */
    Word selectByWord(@Param("word") String word);
    
    /**
     * 根据单词拼写查询单词ID
     * @param word 单词拼写
     * @return 单词ID
     */
    Integer selectWordIdByWord(@Param("word") String word);
    
    /**
     * 根据单词ID查询例句
     * @param wordId 单词ID
     * @return 例句列表
     */
    List<WordExample> selectExamplesByWordId(@Param("wordId") Integer wordId);
}


