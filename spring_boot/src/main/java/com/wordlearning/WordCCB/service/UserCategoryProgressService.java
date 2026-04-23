package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.UserCategoryProgress;

import java.util.List;

/**
 * 用户词库学习进度服务接口
 */
public interface UserCategoryProgressService extends IService<UserCategoryProgress> {

    /**
     * 获取用户所有词库的学习进度，包含词库信息
     * @param userId 用户ID
     * @return 词库学习进度列表
     */
    List<UserCategoryProgress> getUserCategoryProgress(String userId);

    /**
     * 获取用户当前选中的词库学习进度
     * @param userId 用户ID
     * @return 当前选中的词库学习进度
     */
    UserCategoryProgress getCurrentCategoryProgress(String userId);

    /**
     * 切换用户当前学习的词库
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @return 更新后的词库学习进度
     */
    UserCategoryProgress switchCategory(String userId, Long categoryId);

    /**
     * 初始化用户的词库学习进度
     * @param userId 用户ID
     */
    void initUserCategoryProgress(String userId);

    /**
     * 更新用户在指定词库的已学习单词数
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @param increment 增加的单词数
     */
    void updateCurrentWords(String userId, Long categoryId, Integer increment);

    /**
     * 获取用户在指定词库的已学习单词数量
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @return 已学习单词数量
     */
    Integer getCurrentWordsByCategory(String userId, Long categoryId);
}
