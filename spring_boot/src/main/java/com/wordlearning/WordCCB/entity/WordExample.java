package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 单词例句实体类
 * 对应tb_voc_examples表
 */
@TableName("tb_voc_examples")
@Data
public class WordExample {
    
    @TableId(type = IdType.AUTO)
    private Integer exapid;     // 主键ID
    
    private Integer wordid;     // 单词ID(关联stardict表的id)
    
    private String en;          // 英文例句
    
    private String cn;          // 中文翻译
    
    private Integer heat;       // 热度
    
    private String adddate;     // 添加时间
}
