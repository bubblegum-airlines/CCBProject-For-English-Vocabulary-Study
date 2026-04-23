package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 学习记录实体类
 * 记录用户每天的学习情况
 */
@Data
public class DateRecord {
    
    @TableId(type = IdType.AUTO)
    private Integer recordId;
    
    private String userId;        // 用户ID
    
    private Date date;            // 学习日期
    
    private Integer learnCount;   // 学习单词数
    
    private Integer reviewCount;  // 复习单词数
    
    private Integer learningTime; // 学习时长（分钟）
    
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;      // 创建时间
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;      // 更新时间
    
    // 以下字段用于统计查询，不存储在数据库中
    @TableField(exist = false)
    private Integer totalLearnWords;     // 总学习单词数
    
    @TableField(exist = false)
    private Integer totalReviewWords;    // 总复习单词数
    
    @TableField(exist = false)
    private Integer totalLearningTime;   // 总学习时长
    
    @TableField(exist = false)
    private Integer learningDays;        // 学习天数
}