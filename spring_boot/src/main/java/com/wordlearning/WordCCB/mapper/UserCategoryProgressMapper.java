package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.UserCategoryProgress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


import java.util.List;

/**
 * 用户词库学习进度Mapper接口
 */
@Mapper
public interface UserCategoryProgressMapper extends BaseMapper<UserCategoryProgress> {

    /**
     * 获取用户所有词库的学习进度，包含词库信息
     * @param userId 用户ID
     * @return 词库学习进度列表
     */
    List<UserCategoryProgress> getUserCategoryProgressWithDetails(@Param("userId") String userId);

    /**
     * 获取用户当前选中的词库学习进度
     * @param userId 用户ID
     * @return 当前选中的词库学习进度
     */
    UserCategoryProgress getCurrentUserCategory(@Param("userId") String userId);

    /**
     * 取消用户所有词库的选中状态
     * @param userId 用户ID
     */
    void unselectAllCategories(@Param("userId") String userId);
    
    /**
     * 设置指定词库为选中状态
     * @param userId 用户ID
     * @param categoryId 词库ID
     */
    void selectCategory(@Param("userId") String userId, @Param("categoryId") Long categoryId);

    /**
     * 更新用户在指定词库的已学习单词数
     * @param userId 用户ID
     * @param categoryId 词库ID
     * @param increment 增加的单词数
     */
    void updateCurrentWords(@Param("userId") String userId, @Param("categoryId") Long categoryId, @Param("increment") Integer increment);
    

}
