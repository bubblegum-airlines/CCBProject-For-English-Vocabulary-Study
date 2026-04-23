package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.PageResult;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LibraryComment;
import com.wordlearning.WordCCB.service.LibraryCommentService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 词库评论控制器
 * 处理词库评论相关的HTTP请求
 */
@RestController
@RequestMapping("/comment")
public class LibraryCommentController {
    
    private static final Logger log = LoggerFactory.getLogger(LibraryCommentController.class);
    
    @Autowired
    private LibraryCommentService libraryCommentService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 从token中获取用户ID，支持普通用户和管理员token
     */
    private String getUserIdFromToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7);
                // 先尝试解析为普通用户token
                String userId = jwtUtil.getUserIdFromToken(tokenValue, "user");
                if (userId == null) {
                    // 如果失败，尝试解析为管理员token
                    userId = jwtUtil.getUserIdFromToken(tokenValue, "admin");
                }
                return userId;
            }
        } catch (Exception e) {
            log.error("解析token失败: {}", e.getMessage(), e);
        }
        return null;
    }
    
    /**
     * 添加评论
     * @param comment 评论信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> addComment(@RequestHeader(name = "Authorization", required = false) String token, @RequestBody LibraryComment comment) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            // 设置评论的用户ID
            comment.setUserId(userId);
            return libraryCommentService.addComment(comment);
        } catch (Exception e) {
            return Result.error("添加评论失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取词库评论列表
     * @param libraryId 词库ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 评论分页结果
     */
    @GetMapping("/list/{libraryId}")
    public Result<?> getCommentsByLibraryId(
            @PathVariable Long libraryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token中获取currentUserId
        String currentUserId = null;
        if (token != null) {
            currentUserId = getUserIdFromToken(token);
        }
        return libraryCommentService.getCommentsByLibraryId(String.valueOf(libraryId), pageNum, pageSize, currentUserId);
    }
    
    /**
     * 点赞评论
     * @param commentId 评论ID
     * @return 操作结果
     */
    @PostMapping("/like/{commentId}")
    public Result<?> likeComment(@PathVariable Long commentId, @RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            return libraryCommentService.likeComment(commentId, userId);
        } catch (Exception e) {
            return Result.error("点赞失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消点赞
     * @param commentId 评论ID
     * @return 操作结果
     */
    @PostMapping("/unlike/{commentId}")
    public Result<?> unlikeComment(@PathVariable Long commentId, @RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            return libraryCommentService.unlikeComment(commentId, userId);
        } catch (Exception e) {
            return Result.error("取消点赞失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取热门评论
     * @param libraryId 词库ID
     * @param limit 获取数量
     * @return 热门评论列表
     */
    @GetMapping("/hot/{libraryId}")
    public Result<?> getHotComments(
            @PathVariable Long libraryId,
            @RequestParam(defaultValue = "5") Integer limit) {
        return libraryCommentService.getHotComments(String.valueOf(libraryId), limit);
    }
    
    /**
     * 删除评论
     * @param commentId 评论ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{commentId}")
    public Result<?> deleteComment(@PathVariable Long commentId, @RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            
            // 获取token类型
            String tokenType = null;
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7);
                tokenType = jwtUtil.getTokenType(tokenValue);
            }
            
            return libraryCommentService.deleteComment(commentId, userId, tokenType);
        } catch (Exception e) {
            return Result.error("删除评论失败: " + e.getMessage());
        }
    }
}