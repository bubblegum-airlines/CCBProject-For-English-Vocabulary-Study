package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 带有收藏状态的单词实体类
 * 用于返回包含收藏信息的单词数据
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WordWithFavorite extends Word {
    
    /**
     * 收藏状态（1=已收藏，0=未收藏）
     */
    @TableField(exist = false)
    private Integer favorites;
    
    /**
     * 记忆阶段
     */
    @TableField(exist = false)
    private Integer phase;
    
    /**
     * 是否已掌握
     */
    @TableField(exist = false)
    private Integer isMastered;
}
