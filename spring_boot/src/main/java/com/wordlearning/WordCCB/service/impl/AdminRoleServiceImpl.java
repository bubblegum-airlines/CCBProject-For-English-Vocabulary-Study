package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.AdminRole;
import com.wordlearning.WordCCB.mapper.AdminRoleMapper;
import com.wordlearning.WordCCB.service.AdminRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员角色服务实现类
 */
@Service
public class AdminRoleServiceImpl extends ServiceImpl<AdminRoleMapper, AdminRole> implements AdminRoleService {

    @Override
    public List<AdminRole> getAllRoles() {
        return baseMapper.selectList(new QueryWrapper<>());
    }

    @Override
    public boolean createRole(AdminRole role) {
        // 验证角色名是否已存在
        QueryWrapper<AdminRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_name", role.getRoleName());
        if (baseMapper.selectCount(queryWrapper) > 0) {
            return false; // 角色名已存在
        }
        
        return baseMapper.insert(role) > 0;
    }

    @Override
    public boolean updateRole(AdminRole role) {
        // 验证角色是否存在
        if (!roleExists(role.getId())) {
            return false;
        }
        
        // 如果修改了角色名，检查是否与其他角色重复
        AdminRole oldRole = baseMapper.selectById(role.getId());
        if (!oldRole.getRoleName().equals(role.getRoleName())) {
            QueryWrapper<AdminRole> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("role_name", role.getRoleName());
            queryWrapper.ne("id", role.getId()); // 排除当前角色
            if (baseMapper.selectCount(queryWrapper) > 0) {
                return false; // 角色名已存在
            }
        }
        
        return baseMapper.updateById(role) > 0;
    }

    @Override
    public boolean deleteRole(Long id) {
        // 不允许删除ID为1的超级管理员角色
        if (id == 1) {
            return false;
        }
        
        // 验证角色是否存在
        if (!roleExists(id)) {
            return false;
        }
        
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public boolean roleExists(Long id) {
        return baseMapper.selectById(id) != null;
    }
}
