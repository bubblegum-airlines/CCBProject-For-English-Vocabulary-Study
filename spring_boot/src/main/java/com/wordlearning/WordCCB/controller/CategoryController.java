package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LibraryIndex;
import com.wordlearning.WordCCB.entity.UserCategoryProgress;
import com.wordlearning.WordCCB.service.LibraryIndexService;
import com.wordlearning.WordCCB.service.UserCategoryProgressService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 词库控制器
 * 处理词库相关的API请求
 */
@RestController
@RequestMapping("/category")
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);
    
    @Autowired
    private LibraryIndexService libraryIndexService;

    @Autowired
    private UserCategoryProgressService userCategoryProgressService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 从token中获取用户ID
     */
    private String getUserIdFromToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7);
                return jwtUtil.getUserIdFromToken(tokenValue, "user");
            }
        } catch (Exception e) {
            log.error("解析token失败: {}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 获取所有词库列表
     * @return 词库列表
     */
    @GetMapping("/list")
    public Result<List<LibraryIndex>> getAllCategories(@RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            // 从数据库获取词库列表，使用token中获取的真实用户ID
            List<LibraryIndex> libraries = libraryIndexService.getAvailableLibraries(userId);
            return Result.success(libraries);
        } catch (Exception e) {
            return Result.error("获取词库列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户所有词库的学习进度
     * @return 词库学习进度列表
     */
    @GetMapping("/progress")
    public Result<List<UserCategoryProgress>> getUserCategoryProgress(@RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            List<UserCategoryProgress> progressList = userCategoryProgressService.getUserCategoryProgress(userId);
            return Result.success(progressList);
        } catch (Exception e) {
            return Result.error("获取词库学习进度失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户当前选中的词库信息
     * @return 当前选中的词库信息
     */
    @GetMapping("/current")
    public Result<UserCategoryProgress> getCurrentCategory(@RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            UserCategoryProgress currentProgress = userCategoryProgressService.getCurrentCategoryProgress(userId);
            return Result.success(currentProgress);
        } catch (Exception e) {
            return Result.error("获取当前选中词库信息失败: " + e.getMessage());
        }
    }

    /**
     * 切换用户当前学习的词库
     * @param categoryId 词库ID
     * @return 更新后的词库信息
     */
    @PostMapping("/switch")
    public Result<UserCategoryProgress> switchCategory(@RequestHeader(name = "Authorization", required = false) String token, @RequestParam Long categoryId) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            UserCategoryProgress progress = userCategoryProgressService.switchCategory(userId, categoryId);
            return Result.success(progress);
        } catch (Exception e) {
            return Result.error("切换词库失败: " + e.getMessage());
        }
    }

    /**
     * 更新词库的单词数量统计
     * @return 操作结果
     */
    @PostMapping("/update-count")
    public Result<Void> updateCategoryWordCount() {
        // 对于每个词库，更新其单词数量
        // 先获取所有官方词库
        List<LibraryIndex> libraries = libraryIndexService.getAvailableLibraries("1");
        for (LibraryIndex library : libraries) {
            libraryIndexService.updateWordCount(library.getLibraryId());
        }
        return Result.success(null);
    }
}