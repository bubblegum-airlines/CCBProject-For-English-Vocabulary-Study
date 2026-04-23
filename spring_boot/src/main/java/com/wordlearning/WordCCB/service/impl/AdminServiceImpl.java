package com.wordlearning.WordCCB.service.impl;

import com.wordlearning.WordCCB.entity.Admin;
import com.wordlearning.WordCCB.mapper.AdminMapper;
import com.wordlearning.WordCCB.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

/**
 * 管理员服务实现类
 */
@Service
public class AdminServiceImpl implements AdminService {
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Override
    public Admin login(String username, String password, String ip) {
        try {
            // 根据用户名查询管理员
            Admin admin = adminMapper.findByUsername(username);
            
            // 验证管理员是否存在
            if (admin == null) {
                return null; // 用户不存在
            }
            
            // 验证密码（使用明文验证，与用户登录部分保持一致）
            if (!password.equals(admin.getPassword())) {
                return null; // 密码错误
            }
            
            // 验证状态
            if (admin.getStatus() != 1) {
                return null; // 账号被禁用
            }
            
            // 更新登录信息
                adminMapper.updateLoginInfo(admin.getAdmin_id(), ip);
            
            return admin;
        } catch (Exception e) {
            // 记录异常日志
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public Admin getAdminById(String adminId) {
        try {
            Long id = Long.parseLong(adminId);
            return adminMapper.selectById(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
