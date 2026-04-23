package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 评论点赞记录实体类
 * 存储用户对评论的点赞信息
 */
@Data
@TableName("comment_like")
public class CommentLike {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评论ID
     */
    private Long commentId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 点赞时间
     */
    private Date createTime;
    
    /**
     * 设置用户ID（兼容方法）
     */
    public void setUserIdStr(String userId) {
        this.userId = userId;
    }
}
