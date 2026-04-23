package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.PageResult;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LearningNote;
import com.wordlearning.WordCCB.service.LearningNoteService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 学习笔记控制器
 * 处理学习笔记相关的HTTP请求
 */
@RestController
@RequestMapping("/note")
public class LearningNoteController {
    
    private static final Logger log = LoggerFactory.getLogger(LearningNoteController.class);
    
    @Autowired
    private LearningNoteService learningNoteService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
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
     * 添加学习笔记
     * @param note 笔记信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> addNote(@RequestBody LearningNote note, @RequestHeader("Authorization") String token) {
        // 从token中获取userId
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        // 设置用户ID
        note.setUserId(userId);
        return learningNoteService.addNote(note);
    }
    
    /**
     * 获取词库学习笔记列表
     * @param libraryId 词库ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 笔记分页结果
     */
    @GetMapping("/list/{libraryId}")
    public Result<?> getNotesByLibraryId(
            @PathVariable Long libraryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token中获取currentUserId
        String currentUserId = null;
        if (token != null) {
            currentUserId = getUserIdFromToken(token);
        }
        
        return learningNoteService.getNotesByLibraryId(libraryId, pageNum, pageSize, currentUserId);
    }
    
    /**
     * 获取热门笔记
     * @param libraryId 词库ID（可选）
     * @param limit 获取数量
     * @return 热门笔记列表
     */
    @GetMapping("/hot")
    public Result<?> getHotNotes(
            @RequestParam(required = false) Long libraryId,
            @RequestParam(defaultValue = "5") Integer limit) {
        return learningNoteService.getHotNotes(libraryId, limit);
    }
    
    /**
     * 点赞笔记
     * @param noteId 笔记ID
     * @return 操作结果
     */
    @PostMapping("/like/{noteId}")
    public Result<?> likeNote(@PathVariable Long noteId, @RequestHeader("Authorization") String token) {
        // 从token中获取userId
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        return learningNoteService.likeNote(noteId, userId);
    }

    /**
     * 取消点赞笔记
     * @param noteId 笔记ID
     * @return 操作结果
     */
    @PostMapping("/unlike/{noteId}")
    public Result<?> unlikeNote(@PathVariable Long noteId, @RequestHeader("Authorization") String token) {
        // 从token中获取userId
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        return learningNoteService.unlikeNote(noteId, userId);
    }
    
    /**
     * 更新笔记
     * @param note 笔记信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> updateNote(@RequestBody LearningNote note, @RequestHeader("Authorization") String token) {
        // 从token中获取userId
        String userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "未授权，请重新登录");
        }
        
        // 验证用户是否有权限更新此笔记
        String noteUserId = note.getUserId();
        if (noteUserId == null || !noteUserId.equals(userId)) {
            return Result.error(403, "无权限更新此笔记");
        }
        
        return learningNoteService.updateNote(note);
    }
    
    /**
     * 删除笔记
     * @param noteId 笔记ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{noteId}")
    public Result<?> deleteNote(@PathVariable Long noteId, @RequestHeader("Authorization") String token) {
        // 尝试从user token中获取userId
        String userId = getUserIdFromToken(token);
        
        // 如果user token获取失败，尝试从admin token中获取adminId
        if (userId == null) {
            try {
                if (token != null && token.startsWith("Bearer ")) {
                        String tokenValue = token.substring(7);
                        // 使用JwtUtil解析admin token
                        String adminId = jwtUtil.getUserIdFromToken(tokenValue, "admin");
                        if (adminId != null) {
                        // 管理员可以删除任何笔记，直接调用删除服务
                        return learningNoteService.deleteNote(noteId, null);
                    }
                }
            } catch (Exception e) {
                log.error("解析管理员token失败: {}", e.getMessage(), e);
            }
            
            return Result.error(401, "未授权，请重新登录");
        }
        
        return learningNoteService.deleteNote(noteId, userId);
    }

    /**
     * 获取笔记详情
     * @param noteId 笔记ID
     * @return 笔记详情
     */
    @GetMapping("/detail/{noteId}")
    public Result<?> getNoteDetail(@PathVariable Long noteId, @RequestHeader(value = "Authorization", required = false) String token) {
        String currentUserId = null;
        if (token != null) {
            currentUserId = getUserIdFromToken(token);
        }
        return learningNoteService.getNoteDetail(noteId, currentUserId);
    }

    /**
     * 获取用户发布的笔记
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 笔记分页结果
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<LearningNote>> getNotesByUserId(
            @PathVariable String userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return learningNoteService.getNotesByUserId(userId, pageNum, pageSize);
    }
}