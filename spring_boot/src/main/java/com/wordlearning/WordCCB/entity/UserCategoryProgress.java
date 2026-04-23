package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户词库学习进度实体类
 * 记录用户在各个词库的学习进度
 */
@Data
public class UserCategoryProgress {

    @TableId(type = IdType.AUTO)
    private Long progressId;

    private String userId;        // 用户ID

    private Long categoryId;    // 词库ID

    private Integer currentWords;  // 已学习单词数

    private LocalDateTime lastStudyTime;  // 最后学习时间

    private Boolean isSelected;  // 是否为当前选中的词库

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;  // 创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;  // 更新时间

    // 关联的词库信息，不存储在数据库中，用于查询时返回
    @TableField(exist = false)
    private WordCategory category;  

    // 词库总单词数，不存储在数据库中，用于前端展示学习进度
    @TableField(exist = false)
    private Integer totalWords;
}