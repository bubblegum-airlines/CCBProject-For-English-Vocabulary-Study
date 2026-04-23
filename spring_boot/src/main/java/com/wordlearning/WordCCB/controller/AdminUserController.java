package com.wordlearning.WordCCB.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.User;
import com.wordlearning.WordCCB.service.UserService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户管理控制器
 */
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    private static final Logger logger = LoggerFactory.getLogger(AdminUserController.class);

    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // 从token中获取管理员ID
    private String getAdminIdFromToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7);
                // 使用JwtUtil解析token获取管理员ID
                return jwtUtil.getUserIdFromToken(tokenValue, "admin");
            }
        } catch (Exception e) {
            logger.error("解析管理员token失败: {}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 获取所有用户列表（支持分页和搜索）
     * @param page 当前页码
     * @param size 每页大小
     * @param keyword 搜索关键字（用户ID或用户名）
     * @return 用户列表
     */
    @GetMapping("/list")
    public Result<?> getAllUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 创建分页对象
            Page<User> pageInfo = new Page<>(page, size);
            // 创建查询条件
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();

            // 如果有搜索关键字，添加模糊查询条件
            if (keyword != null && !keyword.isEmpty()) {
                queryWrapper.like("user_id", keyword).or().like("username", keyword);
            }

            // 查询用户列表
            Page<User> userPage = userService.page(pageInfo, queryWrapper);

            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("users", userPage.getRecords());
            result.put("total", userPage.getTotal());
            result.put("current", userPage.getCurrent());
            result.put("size", userPage.getSize());
            result.put("pages", userPage.getPages());

            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取用户列表失败: {}", e.getMessage(), e);
            return Result.error("获取用户列表失败: " + e.getMessage());
        }
    }

    /**
     * 禁用/启用用户账户
     * @param request 包含用户ID和禁用状态的请求
     * @return 操作结果
     */
    @PutMapping("/toggle-status")
    public Result<?> toggleUserStatus(@RequestBody UserStatusRequest request, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (request.getUserId() == null || request.getUserId().isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 根据用户ID查询用户
            User user = userService.getUserById(request.getUserId());
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 更新用户状态（deleted字段：0=正常，1=禁用）
            user.setDeleted(request.isDisabled() ? 1 : 0);
            boolean success = userService.updateById(user);

            if (success) {
                return Result.success(request.isDisabled() ? "用户已禁用" : "用户已启用");
            } else {
                return Result.error("更新用户状态失败");
            }
        } catch (Exception e) {
            logger.error("更新用户状态失败: {}", e.getMessage(), e);
            return Result.error("更新用户状态失败: " + e.getMessage());
        }
    }

    /**
     * 重置用户密码
     * @param request 包含用户ID和新密码的请求
     * @return 操作结果
     */
    @PutMapping("/reset-password")
    public Result<?> resetUserPassword(@RequestBody ResetPasswordRequest request, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (request.getUserId() == null || request.getUserId().isEmpty()) {
                return Result.error("用户ID不能为空");
            }
            if (request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
                return Result.error("新密码不能为空");
            }

            // 根据用户ID查询用户
            User user = userService.getUserById(request.getUserId());
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 直接更新密码（不需要旧密码）
            user.setPassword(request.getNewPassword());
            boolean success = userService.updateById(user);

            if (success) {
                return Result.success("密码重置成功");
            } else {
                return Result.error("密码重置失败");
            }
        } catch (Exception e) {
            logger.error("重置用户密码失败: {}", e.getMessage(), e);
            return Result.error("重置用户密码失败: " + e.getMessage());
        }
    }

    /**
     * 重置用户头像
     * @param request 包含用户ID和默认头像URL的请求
     * @return 操作结果
     */
    @PutMapping("/reset-avatar")
    public Result<?> resetUserAvatar(@RequestBody ResetAvatarRequest request, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (request.getUserId() == null || request.getUserId().isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 根据用户ID查询用户
            User user = userService.getUserById(request.getUserId());
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 重置头像为默认值（如果没有提供默认头像URL，则使用空字符串）
            String defaultAvatarUrl = request.getDefaultAvatarUrl() != null ? request.getDefaultAvatarUrl() : "/uploads/avatars/default_avatar.jpg";
            user.setAvatarUrl(defaultAvatarUrl);
            boolean success = userService.updateById(user);

            if (success) {
                return Result.success("头像重置成功");
            } else {
                return Result.error("头像重置失败");
            }
        } catch (Exception e) {
            logger.error("重置用户头像失败: {}", e.getMessage(), e);
            return Result.error("重置用户头像失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID或用户名搜索用户
     * @param keyword 搜索关键字（用户ID或用户名）
     * @return 用户列表
     */
    @GetMapping("/search")
    public Result<?> searchUsers(@RequestParam String keyword, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (keyword == null || keyword.isEmpty()) {
                return Result.error("搜索关键字不能为空");
            }

            // 创建查询条件
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.like("user_id", keyword).or().like("username", keyword);

            // 查询用户列表
            List<User> users = userService.list(queryWrapper);

            return Result.success(users);
        } catch (Exception e) {
            logger.error("搜索用户失败: {}", e.getMessage(), e);
            return Result.error("搜索用户失败: " + e.getMessage());
        }
    }

    /**
     * 获取单个用户的详细信息
     * @param userId 用户ID
     * @return 用户详细信息
     */
    @GetMapping("/detail/{userId}")
    public Result<?> getUserDetail(@PathVariable String userId, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (userId == null || userId.isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 查询用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 返回用户详细信息（不包括密码）
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("user_id", user.getUserId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("register_time", user.getRegisterTime());
            userInfo.put("current_category_id", user.getCurrentCategoryId());
            userInfo.put("current_learned_count", user.getCurrentLearnedCount());
            userInfo.put("current_total_words", user.getCurrentTotalWords());
            userInfo.put("learning_target", user.getLearningTarget());
            userInfo.put("total_learning_time", user.getTotalLearningTime());
            userInfo.put("deleted", user.getDeleted());
            userInfo.put("avatar_url", user.getAvatarUrl());

            return Result.success(userInfo);
        } catch (Exception e) {
            logger.error("获取用户详情失败: {}", e.getMessage(), e);
            return Result.error("获取用户详情失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param user 用户信息
     * @return 操作结果
     */
    @PutMapping("/update/{userId}")
    public Result<?> updateUserInfo(@PathVariable String userId, @RequestBody User user, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (userId == null || userId.isEmpty()) {
                return Result.error("用户ID不能为空");
            }
            if (!userId.equals(user.getUserId())) {
                return Result.error("用户ID不匹配");
            }

            // 更新用户信息（不更新密码）
            User existingUser = userService.getUserById(userId);
            if (existingUser == null) {
                return Result.error("用户不存在");
            }

            // 设置不允许更新的字段
            user.setPassword(existingUser.getPassword());

            boolean success = userService.updateById(user);

            if (success) {
                return Result.success("用户信息更新成功");
            } else {
                return Result.error("用户信息更新失败");
            }
        } catch (Exception e) {
            logger.error("更新用户信息失败: {}", e.getMessage(), e);
            return Result.error("更新用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 删除用户账户
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{userId}")
    public Result<?> deleteUser(@PathVariable String userId, @RequestHeader("Authorization") String token) {
        // 验证管理员token
        String adminId = getAdminIdFromToken(token);
        if (adminId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        try {
            // 参数验证
            if (userId == null || userId.isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 根据用户ID查询用户
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 软删除用户（标记为已删除）
            user.setDeleted(1);
            boolean success = userService.updateById(user);

            if (success) {
                return Result.success("用户已删除");
            } else {
                return Result.error("删除用户失败");
            }
        } catch (Exception e) {
            logger.error("删除用户失败: {}", e.getMessage(), e);
            return Result.error("删除用户失败: " + e.getMessage());
        }
    }

    // 请求参数类
    static class UserStatusRequest {
        private String userId;
        private boolean disabled;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public boolean isDisabled() {
            return disabled;
        }

        public void setDisabled(boolean disabled) {
            this.disabled = disabled;
        }
    }

    static class ResetPasswordRequest {
        private String userId;
        private String newPassword;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }

    static class ResetAvatarRequest {
        private String userId;
        private String defaultAvatarUrl;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getDefaultAvatarUrl() {
            return defaultAvatarUrl;
        }

        public void setDefaultAvatarUrl(String defaultAvatarUrl) {
            this.defaultAvatarUrl = defaultAvatarUrl;
        }
    }
}
