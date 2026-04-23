package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.User;
import com.wordlearning.WordCCB.mapper.UserMapper;
import com.wordlearning.WordCCB.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public User login(String userId, String password) {
        // 使用现有的selectByUserIdAndPassword方法
        return userMapper.selectByUserIdAndPassword(userId, password);
    }
    
    @Override
    public boolean register(User user) {
        try {
            // 参数验证
            if (user == null) {
                logger.error("注册用户对象为空");
                return false;
            }
            
            // 检查必填字段
            if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
                logger.error("用户ID为空");
                throw new IllegalArgumentException("用户ID不能为空");
            }
            
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                logger.error("用户名为空");
                throw new IllegalArgumentException("用户名不能为空");
            }
            
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                logger.error("密码为空");
                throw new IllegalArgumentException("密码不能为空");
            }
            
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                logger.error("邮箱为空");
                throw new IllegalArgumentException("邮箱不能为空");
            }
            
            // 检查用户ID是否已存在
            User existingUser = userMapper.selectByUserId(user.getUserId());
            if (existingUser != null) {
                logger.warn("用户ID已存在: {}", user.getUserId());
                return false;
            }
            
            // 设置默认值
            if (user.getDeleted() == null) {
                user.setDeleted(0); // 默认0表示正常账号
            }
            
            if (user.getRegisterTime() == null) {
                user.setRegisterTime(new java.util.Date()); // 设置当前时间为注册时间
            }
            
            // 使用MyBatis-Plus的save方法保存用户
            boolean result = this.save(user);
            
            if (result) {
                logger.info("用户注册成功: {}", user.getUserId());
            } else {
                logger.error("用户注册失败: {}", user.getUserId());
            }
            
            return result;
        } catch (Exception e) {
            logger.error("用户注册异常: {}", e.getMessage(), e);
            throw e; // 重新抛出异常，让控制器处理
        }
    }
    
    @Override
    public User getUserById(String userId) {
        // 根据用户ID查询用户
        return userMapper.selectById(userId);
    }
    
    @Override
    public boolean updateUserCategory(String userId, Long categoryId) {
        try {
            // 日志记录参数信息
            logger.info("更新用户词库: userId = {}, categoryId = {}", userId, categoryId);
            
            // 参数有效性检查
            if (userId == null || userId.isEmpty()) {
                logger.error("用户ID为空");
                return false;
            }
            
            if (categoryId == null || categoryId <= 0) {
                logger.warn("词库ID无效: {}", categoryId);
                // 不执行更新，返回false
                return false;
            }
            
            // 执行更新
            int updatedRows = userMapper.updateUserCategory(userId, categoryId);
            logger.info("词库更新结果: 更新了 {} 行", updatedRows);
            
            return updatedRows > 0;
        } catch (Exception e) {
            logger.error("更新用户词库时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 更新用户当前选择的词库和总单词数
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @param totalWords 总单词数
     * @return 是否更新成功
     */
    @Override
    public boolean updateUserCategory(String userId, Long categoryId, Integer totalWords) {
        try {
            // 日志记录参数信息
            logger.info("更新用户词库和总单词数: userId = {}, categoryId = {}, totalWords = {}", userId, categoryId, totalWords);
            
            // 参数有效性检查
            if (userId == null || userId.isEmpty()) {
                logger.error("用户ID为空");
                return false;
            }
            
            if (categoryId == null || categoryId <= 0) {
                logger.warn("词库ID无效: {}", categoryId);
                return false;
            }
            
            if (totalWords == null || totalWords < 0) {
                logger.warn("总单词数无效: {}", totalWords);
                return false;
            }
            
            // 执行更新
            int updatedRows = userMapper.updateUserCategoryWithWords(userId, categoryId, totalWords);
            logger.info("词库和总单词数更新结果: 更新了 {} 行", updatedRows);
            
            return updatedRows > 0;
        } catch (Exception e) {
            logger.error("更新用户词库和总单词数时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean updateLearningTarget(String userId, Integer learningTarget) {
        try {
            // 日志记录参数信息
            logger.info("更新用户学习目标量: userId = {}, learningTarget = {}", userId, learningTarget);
            
            // 参数有效性检查
            if (userId == null || userId.isEmpty()) {
                logger.error("用户ID为空");
                return false;
            }
            
            if (learningTarget == null || learningTarget <= 0) {
                logger.warn("学习目标量无效: {}", learningTarget);
                // 不执行更新，返回false
                return false;
            }
            
            // 执行更新
            // 直接使用MyBatis-Plus的update方法
            User user = new User();
            user.setUserId(userId);
            user.setLearningTarget(learningTarget);
            
            // 使用updateById方法更新指定字段
            boolean result = this.updateById(user);
            logger.info("学习目标量更新结果: {}", result);
            
            return result;
        } catch (Exception e) {
            logger.error("更新用户学习目标量时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean updateUsername(String userId, String username) {
        try {
            logger.info("更新用户名称: userId = {}, username = {}", userId, username);
            
            if (userId == null || userId.isEmpty() || username == null || username.trim().isEmpty()) {
                logger.error("用户ID或用户名参数无效");
                return false;
            }
            
            // 执行更新
            User user = new User();
            user.setUserId(userId);
            user.setUsername(username);
            boolean result = this.updateById(user);
            logger.info("用户名更新结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("更新用户名时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean updatePassword(String userId, String oldPassword, String newPassword) {
        try {
            logger.info("更新用户密码: userId = {}", userId);
            
            if (userId == null || userId.isEmpty() || oldPassword == null || newPassword == null || 
                oldPassword.isEmpty() || newPassword.isEmpty()) {
                logger.error("用户ID或密码参数无效");
                return false;
            }
            
            // 验证旧密码是否正确
            User existingUser = userMapper.selectByUserIdAndPassword(userId, oldPassword);
            if (existingUser == null) {
                logger.warn("旧密码不正确: userId = {}", userId);
                return false;
            }
            
            // 执行密码更新
            User user = new User();
            user.setUserId(userId);
            user.setPassword(newPassword);
            boolean result = this.updateById(user);
            logger.info("密码更新结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("更新密码时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean updateAvatar(String userId, String avatarUrl) {
        try {
            logger.info("更新用户头像: userId = {}", userId);
            
            if (userId == null || userId.isEmpty() || avatarUrl == null || avatarUrl.trim().isEmpty()) {
                logger.error("用户ID或头像URL参数无效");
                return false;
            }
            
            // 执行更新
            User user = new User();
            user.setUserId(userId);
            user.setAvatarUrl(avatarUrl);
            boolean result = this.updateById(user);
            logger.info("头像更新结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("更新头像时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean updateEmail(String userId, String email) {
        try {
            logger.info("更新用户邮箱: userId = {}, email = {}", userId, email);
            
            if (userId == null || userId.isEmpty() || email == null || email.trim().isEmpty()) {
                logger.error("用户ID或邮箱参数无效");
                return false;
            }
            
            // 执行更新
            User user = new User();
            user.setUserId(userId);
            user.setEmail(email);
            boolean result = this.updateById(user);
            logger.info("邮箱更新结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("更新邮箱时发生错误: {}", e.getMessage(), e);
            return false;
        }
    }
}