package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 词库评论实体类
 * 存储用户对词库的评论信息
 */
@Data
@TableName("library_comment")
public class LibraryComment {

    /**
     * 评论ID
     */
    @TableId(value = "comment_id")
    private Long id;

    /**
     * 词库ID
     */
    @TableField(value = "library_id")
    private String libraryId;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 点赞数
     */
    @TableField(value = "likes_count")
    private Integer likeCount;

    /**
     * 是否被管理员置顶
     */
    private Boolean isTop;

    /**
     * 是否为官方评论
     */
    private Boolean isOfficial;

    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 是否已点赞（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private Boolean isLiked;
}
