package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.AdminRole;

/**
 * 管理员角色服务接口
 */
public interface AdminRoleService extends IService<AdminRole> {
    
    /**
     * 获取所有角色列表
     * @return 角色列表
     */
    java.util.List<AdminRole> getAllRoles();
    
    /**
     * 创建角色
     * @param role 角色对象
     * @return 是否成功
     */
    boolean createRole(AdminRole role);
    
    /**
     * 更新角色
     * @param role 角色对象
     * @return 是否成功
     */
    boolean updateRole(AdminRole role);
    
    /**
     * 删除角色
     * @param id 角色ID
     * @return 是否成功
     */
    boolean deleteRole(Long id);
    
    /**
     * 检查角色是否存在
     * @param id 角色ID
     * @return 是否存在
     */
    boolean roleExists(Long id);
}
