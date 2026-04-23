package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.MemoryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 记忆记录Mapper
 */
@Mapper
public interface MemoryRecordMapper extends BaseMapper<MemoryRecord> {
    
    /**
     * 查询用户需要复习的单词
     * @param userId 用户ID
     * @return 需要复习的单词列表
     */
    List<MemoryRecord> selectReviewWords(@Param("userId") String userId);
    
    /**
     * 根据词库查询用户需要复习的单词
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @return 需要复习的单词列表
     */
    List<MemoryRecord> selectReviewWordsByCategory(@Param("userId") String userId, @Param("categoryId") Long categoryId);
    
    /**
     * 更新单词记忆状态
     * @param userId 用户ID
     * @param wordId 单词ID
     * @param reviewCount 复习次数
     * @param eFactor 难度因子
     * @param nextReviewTime 下次复习时间
     * @return 更新结果
     */
    int updateMemoryStatus(@Param("userId") String userId, @Param("wordId") String wordId, 
                          @Param("reviewCount") int reviewCount, @Param("eFactor") double eFactor, 
                          @Param("nextReviewTime") java.util.Date nextReviewTime);
    
    /**
     * 查询用户已学习的单词数量
     * @param userId 用户ID
     * @return 已学习单词数量
     */
    int selectLearnedWordCount(@Param("userId") String userId);
    
    /**
     * 查询用户今日学习的单词数量
     * @param userId 用户ID
     * @return 今日学习单词数量
     */
    int selectTodayLearnedCount(@Param("userId") String userId);
    
    /**
     * 查询用户本周学习的单词数量
     * @param userId 用户ID
     * @return 本周学习单词数量
     */
    int selectWeekLearnedCount(@Param("userId") String userId);
    
    /**
     * 查询用户某一天学习的单词数量
     * @param userId 用户ID
     * @param dateStr 日期字符串，格式为yyyy-MM-dd
     * @return 当天学习单词数量
     */
    int selectDayLearnedCount(@Param("userId") String userId, @Param("dateStr") String dateStr);
    
    /**
     * 查询用户已掌握的单词数量
     * @param userId 用户ID
     * @return 已掌握单词数量
     */
    int selectMasteredWordCount(@Param("userId") String userId);
    
    /**
     * 根据用户ID查询收藏的单词
     * @param userId 用户ID
     * @return 收藏的单词列表（关联stardict表）
     */
    List<com.wordlearning.WordCCB.entity.Word> selectFavoriteWords(@Param("userId") String userId);
    
    /**
     * 根据用户ID和单词ID查询记忆记录
     * @param userId 用户ID
     * @param wordId 单词ID
     * @return 记忆记录
     */
    MemoryRecord selectByUserAndWord(@Param("userId") String userId, @Param("wordId") Integer wordId);
    
    /**
     * 更新单词收藏状态
     * @param userId 用户ID
     * @param wordId 单词ID
     * @param favorites 收藏状态（1=收藏，0=取消收藏）
     * @return 更新结果
     */
    int updateFavoritesStatus(@Param("userId") String userId, @Param("wordId") Integer wordId, @Param("favorites") Integer favorites);
    
    /**
     * 如果记录不存在则插入收藏状态
     * @param record 记忆记录对象
     * @return 插入结果
     */
    int insertFavoriteStatus(MemoryRecord record);
    
    /**
     * 获取所有用户学习的单词总量
     * @return 所有用户学习的单词总量
     */
    int selectTotalLearnedWordCount();
}
