package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 词库实体类
 * 用于管理单词分类，如CET4、CET6、托福等
 */
@Data
public class WordCategory {

    @TableId(type = IdType.AUTO)
    private Long categoryId;

    private String categoryName;  // 词库名称，如cet4, cet6, toefl等

    private String description;   // 词库描述

    private Integer totalWords;   // 该词库的总单词数

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;  // 创建时间
}