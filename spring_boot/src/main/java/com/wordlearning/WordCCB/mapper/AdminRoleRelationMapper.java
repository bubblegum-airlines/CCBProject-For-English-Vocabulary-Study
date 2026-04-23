package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.AdminRoleRelation;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 管理员-角色关联Mapper接口
 */
@Repository
public interface AdminRoleRelationMapper extends BaseMapper<AdminRoleRelation> {
    /**
     * 根据管理员ID查询角色ID列表
     * @param adminId 管理员ID
     * @return 角色ID列表
     */
    List<Long> findRoleIdsByAdminId(@Param("adminId") Long adminId);
    
    /**
     * 为管理员分配角色
     * @param adminId 管理员ID
     * @param roleId 角色ID
     */
    void assignRole(@Param("adminId") Long adminId, @Param("roleId") Long roleId);
    
    /**
     * 删除管理员的角色关联
     * @param adminId 管理员ID
     */
    void deleteByAdminId(@Param("adminId") Long adminId);
}
