package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 笔记点赞记录实体类
 * 存储用户对学习笔记的点赞信息
 */
@Data
@TableName("note_like")
public class NoteLike {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 笔记ID
     */
    private Long noteId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 点赞时间
     */
    private Date createTime;
}
