package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 学习笔记实体类
 * 存储用户分享的词库学习笔记
 */
@Data
@TableName("learning_note")
public class LearningNote {

    /**
     * 笔记ID
     */
    @TableId(type = IdType.AUTO)
    private Long noteId;

    /**
     * 词库ID
     */
    private Long libraryId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 笔记内容
     */
    private String content;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
    
    /**
     * 是否已点赞（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private Boolean isLiked;
    
    /**
     * 点赞数（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private Integer likeCount;
}
