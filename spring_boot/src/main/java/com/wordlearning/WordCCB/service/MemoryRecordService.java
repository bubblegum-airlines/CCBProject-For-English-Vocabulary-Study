package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.MemoryRecord;
import com.wordlearning.WordCCB.entity.WordWithFavorite;

import java.util.HashMap;
import java.util.List;

/**
 * 记忆记录服务接口
 */
public interface MemoryRecordService extends IService<MemoryRecord> {
    
    /**
     * 查询用户需要复习的单词
     * @param userId 用户ID
     * @return 需要复习的单词列表
     */
    List<MemoryRecord> getReviewWords(String userId);
    
    /**
     * 记录单词学习
     * @param record 记忆记录对象
     */
    void recordLearning(MemoryRecord record);
    
    /**
     * 更新单词复习状态
     * @param record 记忆记录对象
     */
    void updateReviewStatus(MemoryRecord record);
    
    /**
     * 获取用户已学习的单词数量
     * @param userId 用户ID
     * @return 已学习单词数量
     */
    int getLearnedWordCount(String userId);
    
    /**
     * 获取用户今日学习的单词数量
     * @param userId 用户ID
     * @return 今日学习单词数量
     */
    int getTodayLearnedCount(String userId);
    
    /**
     * 获取用户本周学习的单词数量
     * @param userId 用户ID
     * @return 本周学习单词数量
     */
    int getWeekLearnedCount(String userId);
    
    /**
     * 获取用户已掌握的单词数量
     * @param userId 用户ID
     * @return 已掌握单词数量
     */
    int getMasteredWordCount(String userId);
    
    /**
     * 获取用户学习统计数据
     * @param userId 用户ID
     * @return 包含各种统计数据的HashMap
     */
    HashMap<String, Integer> getLearningStats(String userId);
    
    /**
     * 获取用户周学习统计数据
     * @param userId 用户ID
     * @return 包含过去7天每天学习统计的列表
     */
    List<HashMap<String, Object>> getWeekStats(String userId);
    
    /**
     * 查询用户需要复习的单词，包含收藏状态
     * @param userId 用户ID
     * @return 需要复习的单词列表（包含收藏状态）
     */
    List<WordWithFavorite> getReviewWordsWithFavorite(String userId);
    
    /**
     * 更新单词收藏状态
     * @param userId 用户ID
     * @param wordId 单词ID
     * @param favorites 收藏状态（1=已收藏，0=未收藏）
     * @return 更新是否成功
     */
    boolean updateFavoriteStatus(String userId, String wordId, Integer favorites);
    
    /**
     * 记录学习时长
     * @param userId 用户ID
     * @param learnCount 学习单词数
     * @param reviewCount 复习单词数
     * @param learningTime 学习时长（分钟）
     */
    void recordLearningTime(String userId, int learnCount, int reviewCount, int learningTime);
    
    /**
     * 获取所有用户学习的单词总量
     * @return 所有用户学习的单词总量
     */
    int getAllLearnedWordCount();
}