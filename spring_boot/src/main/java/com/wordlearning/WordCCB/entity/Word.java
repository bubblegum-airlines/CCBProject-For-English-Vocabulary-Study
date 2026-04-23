package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 单词实体类
 * 对应stardict表
 */
@TableName("stardict")
@Data
public class Word {
    
    @TableId(type = IdType.AUTO)
    private Integer id;         // 主键ID
    
    private String word;        // 单词
    
    private String phonetic;    // 音标
    
    private String definition;  // 英文释义
    
    private String translation; // 中文释义
    
    private String pos;         // 词性
    
    private Integer collins;    // 柯林斯星级
    
    private Integer oxford;     // 牛津三千核心词标记
    
    private String tag;         // 单词标签
    
    private Integer bnc;        // 英国国家语料库词频顺序
    
    private Integer frq;        // 当代美国英语语料库词频顺序
    
    private String exchange;    // 时态复数等变换
    
    private String detail;      // 详细解释
    
    private String audio;       // 音频链接
}