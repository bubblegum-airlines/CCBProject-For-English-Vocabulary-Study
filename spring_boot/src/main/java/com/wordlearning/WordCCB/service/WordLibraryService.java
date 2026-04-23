package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordLibrary;

import java.util.List;

/**
 * 词库服务接口
 */
public interface WordLibraryService extends IService<WordLibrary> {
    
    /**
     * 根据词库ID查询词库中的所有单词
     * @param libraryId 词库ID
     * @return 单词列表
     */
    List<Word> getWordsByLibraryId(Long libraryId);
    
    /**
     * 查询用户在指定词库中已学习的单词数量
     * @param userId 用户ID
     * @param libraryId 词库ID
     * @return 已学习单词数量
     */
    int getLearnedCountByUserAndLibrary(String userId, Long libraryId);
    
    /**
     * 查询用户在指定词库中未学习的单词
     * @param userId 用户ID
     * @param libraryId 词库ID
     * @param limit 查询数量限制
     * @return 未学习的单词列表
     */
    List<Word> getUnlearnedWords(String userId, Long libraryId, int limit);
    
    /**
     * 从词库中删除单词
     * @param libraryId 词库ID
     * @param wordId 单词ID
     * @return 删除是否成功
     */
    boolean removeWordFromLibrary(Long libraryId, Integer wordId);
    
    /**
     * 将单词添加到词库
     * @param libraryId 词库ID
     * @param wordId 单词ID
     * @param creatorId 创建者ID
     * @return 添加是否成功
     */
    boolean addWordToLibrary(Long libraryId, Integer wordId, String creatorId);
    
    /**
     * 获取词库中的单词总数
     * @param libraryId 词库ID
     * @return 单词总数
     */
    int getWordCount(Long libraryId);
}