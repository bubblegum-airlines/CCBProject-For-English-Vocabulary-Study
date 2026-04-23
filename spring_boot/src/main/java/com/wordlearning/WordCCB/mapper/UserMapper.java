package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名和密码查询用户
     */
    User selectByUserIdAndPassword(@Param("userId") String userId, @Param("password") String password);
    
    /**
     * 根据用户ID查询用户
     */
    User selectByUserId(@Param("userId") String userId);
    
    /**
     * 更新用户当前选择的词库
     */
    int updateUserCategory(@Param("userId") String userId, @Param("categoryId") Long categoryId);
    
    /**
     * 更新用户当前选择的词库和总单词数
     */
    int updateUserCategoryWithWords(@Param("userId") String userId, @Param("categoryId") Long categoryId, @Param("totalWords") Integer totalWords);
    
    /**
     * 更新用户名
     */
    int updateUsername(@Param("userId") String userId, @Param("username") String username);
    
    /**
     * 更新用户密码
     */
    int updatePassword(@Param("userId") String userId, @Param("oldPassword") String oldPassword, @Param("newPassword") String newPassword);
    
    /**
     * 更新用户头像
     */
    int updateAvatar(@Param("userId") String userId, @Param("avatarUrl") String avatarUrl);
}