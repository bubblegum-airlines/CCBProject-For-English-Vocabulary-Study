package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.DateRecord;

/**
 * 学习记录服务接口
 */
public interface DateRecordService extends IService<DateRecord> {
    
    /**
     * 更新今日学习记录
     * @param userId 用户ID
     * @param learnCount 学习单词数
     * @param reviewCount 复习单词数
     * @param learningTime 学习时长（分钟）
     */
    void updateTodayRecord(String userId, int learnCount, int reviewCount, int learningTime);
    
    /**
     * 获取今日学习记录
     * @param userId 用户ID
     * @return 今日学习记录
     */
    DateRecord getTodayRecord(String userId);
    
    /**
     * 获取用户学习统计信息
     * @param userId 用户ID
     * @return 学习统计信息
     */
    DateRecord getUserStatistics(String userId);
}