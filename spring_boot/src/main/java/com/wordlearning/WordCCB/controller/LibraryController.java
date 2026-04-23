package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LibraryIndex;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.service.LibraryIndexService;
import com.wordlearning.WordCCB.service.WordLibraryService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/library")
public class LibraryController {

    private static final Logger log = LoggerFactory.getLogger(LibraryController.class);
    
    @Autowired
    private LibraryIndexService libraryIndexService;
    
    @Autowired
    private WordLibraryService wordLibraryService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 从token中获取用户ID
     */
    private String getUserIdFromToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7);
                String tokenType = jwtUtil.getTokenType(tokenValue);
                return jwtUtil.getUserIdFromToken(tokenValue, tokenType);
            }
        } catch (Exception e) {
            log.error("解析token失败: {}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 获取用户可选择的词库列表
     */
    @GetMapping("/available")
    public Result<?> getAvailableLibraries(@RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            return Result.success(libraryIndexService.getAvailableLibraries(userId));
        } catch (Exception e) {
            return Result.error("获取词库列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户创建的词库列表
     */
    @GetMapping("/created")
    public Result<?> getUserCreatedLibraries(@RequestHeader(name = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            return Result.success(libraryIndexService.getUserCreatedLibraries(userId));
        } catch (Exception e) {
            return Result.error("获取用户创建的词库列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 增加词库的热门程度计数
     */
    @PostMapping("/increment-popularity/{libraryId}")
    public Result<?> incrementPopularity(@PathVariable Long libraryId) {
        return Result.success(libraryIndexService.incrementPopularity(libraryId));
    }
    
    /**
     * 获取词库中的单词数量
     */
    @GetMapping("/word-count/{libraryId}")
    public Result<?> getWordCount(@PathVariable Long libraryId) {
        return Result.success(wordLibraryService.getWordCount(libraryId));
    }
    
    /**
     * 获取用户在指定词库中已学习的单词数量
     */
    @GetMapping("/learned-count/{libraryId}")
    public Result<?> getLearnedCount(@RequestHeader(name = "Authorization", required = false) String token, @PathVariable Long libraryId) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            return Result.success(wordLibraryService.getLearnedCountByUserAndLibrary(userId, libraryId));
        } catch (Exception e) {
            return Result.error("获取已学习单词数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取词库详情，包括词库基本信息、创建者信息和统计信息
     */
    @GetMapping("/detail/{libraryId}")
    public Result<?> getLibraryDetail(@PathVariable Long libraryId) {
        try {
            Map<String, Object> detail = libraryIndexService.getLibraryDetail(libraryId);
            if (detail != null) {
                return Result.success(detail);
            } else {
                return Result.error("词库不存在或无权访问");
            }
        } catch (Exception e) {
            return Result.error("获取词库详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取词库中的单词列表（分页）
     */
    @GetMapping("/words/{libraryId}")
    public Result<?> getWordsByLibraryId(
            @PathVariable Long libraryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            List<Word> words = wordLibraryService.getWordsByLibraryId(libraryId);
            // 手动分页
            int total = words.size();
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, total);
            List<Word> pageWords;
            if (start >= total) {
                pageWords = new ArrayList<>();
            } else {
                pageWords = words.subList(start, end);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("list", pageWords);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取词库单词列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有词库列表（管理员用）
     */
    @GetMapping("/admin/list")
    public Result<?> getAllLibraries() {
        try {
            List<LibraryIndex> libraries = libraryIndexService.getAllLibraries();
            return Result.success(libraries);
        } catch (Exception e) {
            return Result.error("获取词库列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 转换词库的公开/私有状态
     */
    @PutMapping("/admin/toggle-status/{libraryId}")
    public Result<?> toggleLibraryStatus(@PathVariable Long libraryId) {
        try {
            LibraryIndex library = libraryIndexService.toggleLibraryStatus(libraryId);
            return Result.success(library);
        } catch (Exception e) {
            return Result.error("转换词库状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 设置词库的公开/私有状态
     */
    @PutMapping("/admin/set-status/{libraryId}")
    public Result<?> setLibraryStatus(@PathVariable Long libraryId, @RequestParam Integer isPublic) {
        try {
            LibraryIndex library = libraryIndexService.setLibraryStatus(libraryId, isPublic);
            return Result.success(library);
        } catch (Exception e) {
            return Result.error("设置词库状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除词库
     */
    @DeleteMapping("/admin/delete/{libraryId}")
    public Result<?> deleteLibrary(@PathVariable Long libraryId) {
        try {
            boolean success = libraryIndexService.deleteLibrary(libraryId);
            if (success) {
                return Result.success("词库删除成功");
            } else {
                return Result.error("词库删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除词库失败：" + e.getMessage());
        }
    }
    
    /**
     * 导入词库
     */
    @PostMapping("/import")
    public Result<?> importLibrary(@RequestHeader(name = "Authorization", required = false) String token, @RequestBody Map<String, Object> importData) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            String libraryName = importData.get("libraryName").toString();
            String description = importData.getOrDefault("description", "").toString();
            Integer isPublic = Integer.valueOf(importData.get("isPublic").toString());
            String words = importData.get("words").toString();
            
            List<String> unrecognizedWords = libraryIndexService.importLibrary(userId, libraryName, description, isPublic, words);
            return Result.success(unrecognizedWords);
        } catch (Exception e) {
            return Result.error("导入词库失败：" + e.getMessage());
        }
    }
}