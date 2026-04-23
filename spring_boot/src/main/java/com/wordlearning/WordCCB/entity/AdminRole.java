package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员角色实体类
 */
@Data
@TableName("admin_role")
public class AdminRole {
    private Long id;             // 角色ID
    private String roleName;     // 角色名称
    private String description;  // 角色描述
    private Integer sort;        // 排序
    private Integer status;      // 状态：0-禁用，1-启用
    private LocalDateTime createTime;  // 创建时间
    private LocalDateTime updateTime;  // 更新时间
}
