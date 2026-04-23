package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.DateRecord;
import com.wordlearning.WordCCB.mapper.DateRecordMapper;
import com.wordlearning.WordCCB.service.DateRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

/**
 * 学习记录服务实现类
 */
@Service
public class DateRecordServiceImpl extends ServiceImpl<DateRecordMapper, DateRecord> implements DateRecordService {
    
    @Autowired
    private DateRecordMapper dateRecordMapper;
    
    @Override
    public void updateTodayRecord(String userId, int learnCount, int reviewCount, int learningTime) {
        LocalDate today = LocalDate.now();
        String dateStr = today.toString();
        
        // 直接调用Mapper方法，避免使用实体类的getter/setter
        int result = dateRecordMapper.updateTodayRecord(userId, dateStr, learnCount, reviewCount, learningTime);
        
        if (result == 0) {
            // 如果更新失败（记录不存在），则插入新记录
            dateRecordMapper.insertTodayRecord(userId, dateStr, learnCount, reviewCount, learningTime);
        }
    }
    
    @Override
    public DateRecord getTodayRecord(String userId) {
        LocalDate today = LocalDate.now();
        return dateRecordMapper.selectByUserAndDate(userId, today.toString());
    }
    
    @Override
    public DateRecord getUserStatistics(String userId) {
        return dateRecordMapper.selectUserStatistics(userId);
    }
}