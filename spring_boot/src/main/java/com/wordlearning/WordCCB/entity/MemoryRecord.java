package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 已背诵单词表实体类
 * 存储哪些单词被哪些用户背过了，没背过的不在此表
 */
@Data
@TableName("memory_record")
public class MemoryRecord {
    
    @TableId(type = IdType.AUTO)
    private Integer id;             // 主键ID
    
    private String userId;          // 用户ID
    
    private Integer wordId;         // 单词ID（与stardict表关联）
    
    private Integer reviewCount;    // 复习次数
    
    private Date nextReviewTime;    // 下次复习时间
    
    private Integer isMastered;     // 是否已掌握（bool，1=已掌握，0=未掌握）
    
    private Integer favorites;      // 收藏状态（1=已收藏，0=未收藏）
    
    private Double eFactor;         // 难度因子（SM-2算法使用）
    
    @TableField(exist = false)
    private Integer quality;        // 质量评分（0-5，SM-2算法使用，不存储到数据库）
    
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;        // 首次学习时间
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;        // 更新时间（每次复习/状态变更时自动更新）
    
    // 确保用户和单词的组合唯一
    // 唯一索引已通过@TableIndex在类级别定义
}