package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 管理员-角色关联表实体类
 */
@Data
@TableName("admin_role_relation")
public class AdminRoleRelation {
    private Long id;             // 主键ID
    private Long adminId;        // 管理员ID
    private Long roleId;         // 角色ID
}
