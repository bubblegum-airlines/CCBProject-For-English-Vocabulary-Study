package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 词库表实体类
 * 存储哪些单词属于哪些词库
 */
@Data
@TableName("word_library")
public class WordLibrary {
    
    @TableId(type = IdType.AUTO)
    private Long id;         // 主键ID
    
    private String creatorId;  // 创建人ID
    
    private Long libraryId;  // 词库ID（与词库索引表关联）
    
    private Integer wordId;  // 单词ID（与stardict表关联）
    
    @TableField(fill = FieldFill.INSERT)
    private java.util.Date createTime;  // 创建时间
}