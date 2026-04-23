package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class User {
    
    @TableId(type = IdType.INPUT)
    private String userId;        // 用户ID
    
    private String username;      // 用户名
    
    private String password;      // 密码
    
    private String email;         // 注册邮箱
    
    private Date registerTime;    // 注册时间
    
    private Long currentCategoryId;  // 当前选择词库id
    
    private Integer currentLearnedCount; // 当前词库已学习数量
    
    private Integer currentTotalWords;   // 当前词库单词总量
    
    private Integer learningTarget;   // 学习目标量（用户设定的学习目标）
    
    private Integer totalLearningTime; // 总学习时间（单位：分钟）
    
    private Integer deleted;      // 已删除账号（bool，1=已删除，0=正常）
    
    private String avatarUrl;     // 用户头像URL
    
    @TableField(exist = false)
    private String phone;         // 手机号（旧字段，保留兼容）
}