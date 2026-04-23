package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 管理员实体类
 */
@Data
@TableName("admin")
public class Admin {
    @TableId(value = "admin_id", type = IdType.AUTO)
    private Long admin_id;       // 管理员ID
    
    @TableField("admin_name")
    private String admin_name;   // 用户名
    
    @TableField("password")
    private String password;     // 密码（加密存储）
    
    @TableField("nickname")
    private String nickname;     // 昵称
    
    @TableField("email")
    private String email;        // 邮箱
    
    @TableField("status")
    private Integer status;      // 状态：0-禁用，1-启用
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;  // 创建时间
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;  // 更新时间
    
    @TableField("last_login_ip")
    private String lastLoginIp;  // 最后登录IP
    
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;  // 最后登录时间
}
