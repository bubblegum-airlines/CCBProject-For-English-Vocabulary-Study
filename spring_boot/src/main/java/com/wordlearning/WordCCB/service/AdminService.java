package com.wordlearning.WordCCB.service;

import com.wordlearning.WordCCB.entity.Admin;

/**
 * 管理员服务接口
 */
public interface AdminService {
    /**
     * 管理员登录
     * @param username 用户名
     * @param password 密码
     * @param ip 登录IP
     * @return 登录成功返回管理员对象，失败返回null
     */
    Admin login(String username, String password, String ip);
    
    /**
     * 根据ID获取管理员信息
     * @param id 管理员ID
     * @return 管理员对象
     */
    Admin getAdminById(String id);
}
