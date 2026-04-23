package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.User;
import com.wordlearning.WordCCB.service.UserService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            User loginUser = userService.login(loginRequest.userId, loginRequest.password);
            if (loginUser != null) {
                // 生成JWT令牌
                String token = jwtUtil.generateUserToken(loginUser.getUsername(), loginUser.getUserId());
                
                // 构建成功响应，包含token和用户信息（不包括敏感信息）
                Map<String, Object> result = new HashMap<>();
                result.put("token", token);
                
                // 构建安全的用户信息，不返回敏感字段，使用驼峰命名
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", loginUser.getUserId());
                userInfo.put("username", loginUser.getUsername());
                userInfo.put("avatarUrl", loginUser.getAvatarUrl());
                userInfo.put("learningTarget", loginUser.getLearningTarget());
                userInfo.put("category", loginUser.getCurrentCategoryId());
                
                result.put("user", userInfo);
                
                return Result.success(result);
            } else {
                return Result.error("用户名或密码错误");
            }
        } catch (Exception e) {
            return Result.error("登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 登录请求参数类
     */
    static class LoginRequest {
        private String userId;
        private String password;
        // 提供getter方法
        public String getUserId() {
            return userId;
        }
        public void setUserId(String userId) {
            this.userId = userId;
        }
        public String getPassword() {
            return password;
        }
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        try {
            boolean success = userService.register(user);
            if (success) {
                return Result.success("注册成功");
            } else {
                return Result.error("注册失败，用户名已存在");
            }
        } catch (Exception e) {
            return Result.error("注册失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result getUserInfo(@RequestHeader("Authorization") String token) {
        // 从token中获取用户信息
        log.info("请求头中的Authorization: {}", token);
        String userId = getUserIdFromToken(token);
        log.info("从token解析出的userId: {}", userId);
        if (userId == null) {
            log.error("无法从token解析出userId");
            return Result.error(401, "未授权，请重新登录");
        }
        User user = userService.getUserById(userId);
        if (user == null) {
            log.warn("未找到用户，userId: {}", userId);
            return Result.error(404, "用户不存在");
        }
        // 返回用户信息，但不包括密码等敏感信息，使用驼峰命名
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", user.getUserId());
        userInfo.put("username", user.getUsername());
        userInfo.put("avatarUrl", user.getAvatarUrl());
        userInfo.put("learningTarget", user.getLearningTarget());
        userInfo.put("category", user.getCurrentCategoryId());
        return Result.success(userInfo);
    }
    
    // 从token中获取用户ID
    private String getUserIdFromToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7);
                // 使用JwtUtil解析token获取用户ID
                return jwtUtil.getUserIdFromToken(tokenValue, "user");
            }
        } catch (Exception e) {
            log.error("解析token失败: {}", e.getMessage(), e);
        }
        return null;
    }
    
    /**
     * 更新用户名
     */
    @PostMapping("/update-username")
    public Result updateUsername(@RequestBody Map<String, String> request, @RequestHeader("Authorization") String token) {
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        String newUsername = request.get("username");
        if (newUsername == null || newUsername.trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        
        try {
            boolean success = userService.updateUsername(userId, newUsername);
            if (success) {
                return Result.success(null);
            } else {
                return Result.error(500, "用户名更新失败");
            }
        } catch (Exception e) {
            System.err.println("更新用户名失败" + e);
            return Result.error(500, "用户名更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新密码
     */
    @PostMapping("/update-password")
    public Result updatePassword(@RequestBody Map<String, String> request, @RequestHeader("Authorization") String token) {
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            return Result.error(400, "缺少密码参数");
        }
        
        try {
            boolean success = userService.updatePassword(userId, oldPassword, newPassword);
            if (success) {
                return Result.success(null);
            } else {
                return Result.error(400, "原密码错误或密码更新失败");
            }
        } catch (Exception e) {
            System.err.println("更新密码失败" + e);
            return Result.error(500, "密码更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新头像
     */
    @PostMapping("/update-avatar")
    public Result updateAvatar(
            @RequestParam("avatar") MultipartFile file,
            @RequestHeader("Authorization") String token) {
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        if (file.isEmpty()) {
            return Result.error(400, "请选择要上传的头像文件");
        }
        
        // 限制文件大小为2M
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.error(400, "头像文件大小不能超过2MB");
        }
        
        try {
            // 保存头像文件并获取URL
            String avatarUrl = saveAvatarFile(file);
            
            // 更新用户头像URL
            boolean success = userService.updateAvatar(userId, avatarUrl);
            
            if (success) {
                Map<String, String> result = new HashMap<>();
                result.put("avatarUrl", avatarUrl);
                return Result.success(result);
            } else {
                return Result.error(500, "头像更新失败");
            }
        } catch (Exception e) {
            System.err.println("上传头像失败" + e);
            return Result.error(500, "头像上传失败：" + e.getMessage());
        }
    }
    
    // 保存头像文件并返回URL，支持压缩到180x180
    private String saveAvatarFile(MultipartFile file) throws IOException {
        // 生成唯一的文件名称
        String fileName = "avatar_" + System.currentTimeMillis() + ".jpg";
        
        // 创建存储目录（如果不存在）
        String uploadPath = System.getProperty("user.dir") + "/uploads/avatars/";
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            boolean mkdirResult = dir.mkdirs();
            if (!mkdirResult) {
                throw new IOException("创建目录失败: " + uploadPath);
            }
        }

        // 文件保存路径
        String filePath = uploadPath + fileName;

        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            
            // 创建一个180x180的新图像
            BufferedImage resizedImage = new BufferedImage(180, 180, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resizedImage.createGraphics();
            
            // 设置渲染提示以获得更好的质量
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 计算缩放比例，保持原始图片的比例
            int imgWidth = originalImage.getWidth();
            int imgHeight = originalImage.getHeight();
            
            // 计算居中裁剪区域
            int cropX = 0;
            int cropY = 0;
            int cropSize = Math.min(imgWidth, imgHeight);
            
            if (imgWidth > cropSize) {
                cropX = (imgWidth - cropSize) / 2;
            }
            if (imgHeight > cropSize) {
                cropY = (imgHeight - cropSize) / 2;
            }
            
            // 绘制居中裁剪后的图像并调整大小
            g.drawImage(originalImage, 0, 0, 180, 180, cropX, cropY, cropX + cropSize, cropY + cropSize, null);
            g.dispose();
            
            // 保存压缩后的图片
            ImageIO.write(resizedImage, "jpg", new File(filePath));
            
            // 返回完整URL，确保前端可以正确访问静态资源
            return "/uploads/avatars/" + fileName;
        } catch (IOException e) {
            System.err.println("保存头像文件失败: " + e.getMessage());
            throw new IOException("保存头像文件失败", e);
        }
    }
    
    /**
     * 更新邮箱
     */
    @PostMapping("/update-email")
    public Result updateEmail(@RequestBody Map<String, String> request, @RequestHeader("Authorization") String token) {
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        String newEmail = request.get("email");
        if (newEmail == null || newEmail.trim().isEmpty()) {
            return Result.error(400, "邮箱不能为空");
        }
        
        // 简单的邮箱格式验证
        if (!newEmail.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            return Result.error(400, "邮箱格式不正确");
        }
        
        try {
            boolean success = userService.updateEmail(userId, newEmail);
            if (success) {
                return Result.success("邮箱更新成功");
            } else {
                return Result.error(500, "邮箱更新失败");
            }
        } catch (Exception e) {
            System.err.println("更新邮箱失败" + e);
            return Result.error(500, "邮箱更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新用户当前选择的词库
     */
    @PutMapping("/update-category")
    public Result updateUserCategory(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody CategoryUpdateRequest request) {
        // 从token中获取userId
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        // 参数校验
        if (request.getCategoryId() == null || request.getCategoryId() <= 0) {
            return Result.error("词库ID无效");
        }
        
        try {
            // 根据是否提供了totalWords参数调用不同的方法
            boolean result;
            if (request.getTotalWords() != null) {
                // 同时更新词库ID和总单词数
                result = userService.updateUserCategory(userId, request.getCategoryId(), request.getTotalWords());
            } else {
                // 只更新词库ID
                result = userService.updateUserCategory(userId, request.getCategoryId());
            }
            
            if (result) {
                return Result.success("词库更新成功");
            } else {
                return Result.error("词库更新失败");
            }
        } catch (Exception e) {
            log.error("更新用户词库时发生错误: {}", e.getMessage(), e);
            return Result.error("服务器内部错误: " + e.getMessage());
        }
    }
    
    /**
     * 词库更新请求参数类
     */
    static class CategoryUpdateRequest {
        private String userId;
        private Long categoryId;
        private Integer totalWords; // 添加totalWords字段用于更新current_total_words
        
        // getter和setter方法
        public String getUserId() {
            return userId;
        }
        public void setUserId(String userId) {
            this.userId = userId;
        }
        public Long getCategoryId() {
            return categoryId;
        }
        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }
        public Integer getTotalWords() {
            return totalWords;
        }
        public void setTotalWords(Integer totalWords) {
            this.totalWords = totalWords;
        }
    }
    
    /**
     * 更新用户学习目标量
     */
    @PutMapping("/update-learning-target")
    public Result<?> updateLearningTarget(@RequestHeader("Authorization") String token, @RequestBody LearningTargetRequest request) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error(401, "未授权，请重新登录");
            }
            
            boolean success = userService.updateLearningTarget(userId, request.getLearningTarget());
            if (success) {
                return Result.success("学习目标更新成功");
            } else {
                return Result.error("学习目标更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新学习目标失败: " + e.getMessage());
        }
    }
    
    /**
     * 学习目标更新请求参数类
     */
    static class LearningTargetRequest {
        private Integer learningTarget;
        
        // getter和setter方法
        public Integer getLearningTarget() {
            return learningTarget;
        }
        public void setLearningTarget(Integer learningTarget) {
            this.learningTarget = learningTarget;
        }
    }
    
    /**
     * 获取用户公开信息
     * 允许前端通过用户ID直接查询用户的公开信息（不需要登录）
     */
    @GetMapping("/{userId}/public-info")
    public Result getUserPublicInfo(@PathVariable("userId") String userId) {
        try {
            if (userId == null || userId.trim().isEmpty()) {
                return Result.error(400, "用户ID不能为空");
            }
            
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            
            // 返回用户公开信息（不包括敏感信息），使用驼峰命名
            Map<String, Object> publicInfo = new HashMap<>();
            publicInfo.put("userId", user.getUserId());
            publicInfo.put("username", user.getUsername());
            publicInfo.put("avatarUrl", user.getAvatarUrl());
            
            return Result.success(publicInfo);
        } catch (Exception e) {
            log.error("获取用户公开信息失败: {}", e.getMessage(), e);
            return Result.error(500, "服务器内部错误: " + e.getMessage());
        }
    }
}