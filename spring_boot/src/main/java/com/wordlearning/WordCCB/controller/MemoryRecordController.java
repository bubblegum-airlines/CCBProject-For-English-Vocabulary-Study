package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.MemoryRecord;
import com.wordlearning.WordCCB.entity.WordWithFavorite;
import com.wordlearning.WordCCB.service.MemoryRecordService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/memory")
public class MemoryRecordController {

    private static final Logger log = LoggerFactory.getLogger(MemoryRecordController.class);

    @Autowired
    private MemoryRecordService memoryRecordService;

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
     * 获取用户需要复习的单词
     */
    @PostMapping("/reviewWords")
    public Result<?> getReviewWords(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            List<WordWithFavorite> words = memoryRecordService.getReviewWordsWithFavorite(userId);
            return Result.success(words);
        } catch (Exception e) {
            return Result.error("获取复习单词失败: " + e.getMessage());
        }
    }

    /**
     * 记录学习情况
     */
    @PostMapping("/recordLearning")
    public Result<?> recordLearning(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody MemoryRecord record) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            // 确保记录中的userId与token中的一致
            record.setUserId(userId);
            memoryRecordService.recordLearning(record);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("记录学习情况失败: " + e.getMessage());
        }
    }

    /**
     * 更新复习状态
     */
    @PostMapping("/updateReviewStatus")
    public Result<?> updateReviewStatus(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody MemoryRecord record) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            // 确保记录中的userId与token中的一致
            record.setUserId(userId);
            memoryRecordService.updateReviewStatus(record);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("更新复习状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取已学习单词数量
     */
    @PostMapping("/learnedCount")
    public Result<?> getLearnedWordCount(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            return Result.success(memoryRecordService.getLearnedWordCount(userId));
        } catch (Exception e) {
            return Result.error("获取已学习单词数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户学习统计数据
     * 包括今日学习、本周学习、已掌握和总计学习单词数量
     */
    @PostMapping("/learningStats")
    public Result<?> getLearningStats(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            return Result.success(memoryRecordService.getLearningStats(userId));
        } catch (Exception e) {
            return Result.error("获取学习统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户周学习统计数据
     * 包括过去7天每天的学习单词数量和学习时长
     */
    @PostMapping("/weekStats")
    public Result<?> getWeekStats(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            return Result.success(memoryRecordService.getWeekStats(userId));
        } catch (Exception e) {
            return Result.error("获取周学习统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 记录学习时长
     */
    @PostMapping("/recordLearningTime")
    public Result<?> recordLearningTime(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody LearningTimeRequest request) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            memoryRecordService.recordLearningTime(userId, request.learnCount, request.reviewCount, request.learningTime);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("记录学习时长失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新单词收藏状态
     */
    @PostMapping("/updateFavoriteStatus")
    public Result<?> updateFavoriteStatus(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody FavoriteRequest request) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("token无效或已过期");
            }
            boolean success = memoryRecordService.updateFavoriteStatus(
                userId, 
                request.wordId, 
                request.favorites
            );
            return success ? Result.success(null) : Result.error("更新收藏状态失败");
        } catch (Exception e) {
            return Result.error("更新收藏状态失败: " + e.getMessage());
        }
    }
    
    // 请求参数类，用于更新收藏状态
    public static class FavoriteRequest {
        private String userId;
        private String wordId;
        private Integer favorites;
        
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getWordId() {
            return wordId;
        }
        
        public void setWordId(String wordId) {
            this.wordId = wordId;
        }
        
        public Integer getFavorites() {
            return favorites;
        }
        
        public void setFavorites(Integer favorites) {
            this.favorites = favorites;
        }
    }
    
    // 学习时长请求参数类
    public static class LearningTimeRequest {
        public String userId;
        public int learnCount;
        public int reviewCount;
        public int learningTime;
    }
}