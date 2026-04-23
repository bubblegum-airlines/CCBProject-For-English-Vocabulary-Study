package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.DateRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 学习记录Mapper
 */
@Mapper
public interface DateRecordMapper extends BaseMapper<DateRecord> {
    
    /**
     * 根据用户ID和日期查询学习记录
     */
    DateRecord selectByUserAndDate(@Param("userId") String userId, @Param("date") String date);
    
    /**
     * 查询用户的学习统计
     */
    DateRecord selectUserStatistics(@Param("userId") String userId);
    
    /**
     * 更新今日学习记录
     */
    int updateTodayRecord(@Param("userId") String userId, @Param("date") String date,
                         @Param("learnCount") int learnCount, @Param("reviewCount") int reviewCount,
                         @Param("learningTime") int learningTime);
    
    /**
     * 插入今日学习记录
     */
    int insertTodayRecord(@Param("userId") String userId, @Param("date") String date,
                         @Param("learnCount") int learnCount, @Param("reviewCount") int reviewCount,
                         @Param("learningTime") int learningTime);
}