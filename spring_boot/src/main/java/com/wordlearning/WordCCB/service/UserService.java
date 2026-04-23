package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户登录
     * @param userId 用户ID
     * @param password 密码
     * @return 登录成功的用户对象，失败返回null
     */
    User login(String userId, String password);
    
    /**
     * 用户注册
     * @param user 用户对象
     * @return 是否注册成功
     */
    boolean register(User user);
    
    /**
     * 根据用户ID查询用户
     * @param userId 用户ID
     * @return 用户对象
     */
    User getUserById(String userId);
    
    /**
     * 更新用户当前选择的词库
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @return 是否更新成功
     */
    boolean updateUserCategory(String userId, Long categoryId);
    
    /**
     * 更新用户当前选择的词库和总单词数
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @param totalWords 总单词数
     * @return 是否更新成功
     */
    boolean updateUserCategory(String userId, Long categoryId, Integer totalWords);
    
    /**
     * 更新用户名
     * @param userId 用户ID
     * @param username 新用户名
     * @return 是否更新成功
     */
    boolean updateUsername(String userId, String username);
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否更新成功
     */
    boolean updatePassword(String userId, String oldPassword, String newPassword);
    
    /**
     * 更新用户头像
     * @param userId 用户ID
     * @param avatarUrl 头像URL
     * @return 是否更新成功
     */
    boolean updateAvatar(String userId, String avatarUrl);
    
    /**
     * 更新用户学习目标量
     * @param userId 用户ID
     * @param learningTarget 学习目标量
     * @return 是否更新成功
     */
    boolean updateLearningTarget(String userId, Integer learningTarget);
    
    /**
     * 更新用户邮箱
     * @param userId 用户ID
     * @param email 新邮箱地址
     * @return 是否更新成功
     */
    boolean updateEmail(String userId, String email);
}