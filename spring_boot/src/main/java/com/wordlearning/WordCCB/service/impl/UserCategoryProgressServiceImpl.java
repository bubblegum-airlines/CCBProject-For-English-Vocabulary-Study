package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.UserCategoryProgress;
import com.wordlearning.WordCCB.mapper.UserCategoryProgressMapper;
import com.wordlearning.WordCCB.service.UserCategoryProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户词库学习进度服务实现类
 */
@Service
public class UserCategoryProgressServiceImpl extends ServiceImpl<UserCategoryProgressMapper, UserCategoryProgress> implements UserCategoryProgressService {

    @Autowired
    private UserCategoryProgressMapper userCategoryProgressMapper;

    @Override
    public List<UserCategoryProgress> getUserCategoryProgress(String userId) {
        // 调用Mapper方法获取用户词库学习进度列表
        return userCategoryProgressMapper.getUserCategoryProgressWithDetails(userId);
    }

    @Override
    public UserCategoryProgress getCurrentCategoryProgress(String userId) {
        // 获取用户当前选中的词库
        return userCategoryProgressMapper.getCurrentUserCategory(userId);
    }

    @Override
    public UserCategoryProgress switchCategory(String userId, Long categoryId) {
        // 取消所有词库的选中状态
        userCategoryProgressMapper.unselectAllCategories(userId);
        // 设置指定词库为选中状态
        userCategoryProgressMapper.selectCategory(userId, categoryId);
        // 返回当前选中的词库
        return getCurrentCategoryProgress(userId);
    }

    @Override
    public void initUserCategoryProgress(String userId) {
        // 简化实现，什么都不做
    }

    @Override
    public void updateCurrentWords(String userId, Long categoryId, Integer increment) {
        // 更新用户在指定词库的已学习单词数
        userCategoryProgressMapper.updateCurrentWords(userId, categoryId, increment);
    }

    @Override
    public Integer getCurrentWordsByCategory(String userId, Long categoryId) {
        // 简化实现，返回0
        return 0;
    }
}
