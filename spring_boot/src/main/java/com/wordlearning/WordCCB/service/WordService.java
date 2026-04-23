package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordExample;
import com.wordlearning.WordCCB.entity.WordWithFavorite;
import java.util.List;

/**
 * 单词服务接口
 */
public interface WordService extends IService<Word> {
    
    /**
     * 根据等级获取单词列表
     */
    List<Word> getWordsByLevel(int level, int limit);
    
    /**
     * 获取用户未学习的单词
     */
    List<Word> getUnlearnedWords(String userId, int limit);
    
    /**
     * 获取单词详情
     */
    Word getWordDetail(Integer wordId);
    
    /**
     * 根据词库获取单词列表
     * @param categoryName 词库名称
     * @param limit 获取数量限制
     * @return 单词列表
     */
    List<Word> getWordsByCategory(String categoryName, int limit);
    
    /**
     * 获取用户在指定词库中未学习的单词
     * @param userId 用户ID
     * @param categoryName 词库名称
     * @param limit 获取数量限制
     * @return 未学习的单词列表
     */
    List<Word> getUnlearnedWordsByCategory(String userId, String categoryName, int limit);
    
    /**
     * 根据词库名称和单词ID获取单词详情
     * @param wordId 单词ID
     * @param categoryName 词库名称
     * @return 单词详情
     */
    Word getWordDetailByCategory(Integer wordId, String categoryName);
    
    /**
     * 获取用户在指定词库中未学习的单词
     * @param libraryId 词库ID
     * @param userId 用户ID
     * @param limit 获取数量限制
     * @return 未学习的单词列表
     */
    List<Word> getUnlearnedWordsByLibrary(Long libraryId, String userId, int limit);
    
    /**
     * 获取用户在指定词库中未学习的单词，包含收藏状态
     * @param libraryId 词库ID
     * @param userId 用户ID
     * @param limit 获取数量限制
     * @return 未学习的单词列表（包含收藏状态）
     */
    List<WordWithFavorite> getUnlearnedWordsWithFavoriteByLibrary(Long libraryId, String userId, int limit);
    
    /**
     * 获取单词例句
     * @param wordId 单词ID
     * @return 例句列表
     */
    List<WordExample> getWordExamples(Integer wordId);
}