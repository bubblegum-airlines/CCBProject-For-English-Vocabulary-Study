package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.entity.MemoryRecord;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.mapper.MemoryRecordMapper;
import com.wordlearning.WordCCB.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 记忆记录控制器
 * 处理与单词收藏、记忆状态相关的请求
 */
@RestController
@RequestMapping("/memory")
public class MemoryController {

    @Autowired
    private MemoryRecordMapper memoryRecordMapper;

    /**
     * 获取用户收藏的单词列表
     * @param params 请求参数，包含userId
     * @return 收藏单词列表
     */
    @PostMapping("/favoriteWords")
    public Result getFavoriteWords(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            if (userId == null || userId.isEmpty()) {
                return Result.error("用户ID不能为空");
            }
            
            // 调用Mapper获取收藏单词列表
            List<Word> favoriteWords = memoryRecordMapper.selectFavoriteWords(userId);
            return Result.success(favoriteWords);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取收藏单词失败: " + e.getMessage());
        }
    }

    /**
     * 添加单词到收藏
     * @param params 请求参数，包含userId和wordId
     * @return 操作结果
     */
    @PostMapping("/addFavorite")
    public Result addFavorite(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer wordId = params.get("wordId") instanceof Integer ? 
                            (Integer) params.get("wordId") : 
                            Integer.parseInt(params.get("wordId").toString());
            
            if (userId == null || userId.isEmpty() || wordId == null) {
                return Result.error("用户ID和单词ID不能为空");
            }
            
            // 先查询记录是否存在
            MemoryRecord existingRecord = memoryRecordMapper.selectByUserAndWord(userId, wordId);
            if (existingRecord != null) {
                // 更新收藏状态
                int updated = memoryRecordMapper.updateFavoritesStatus(userId, wordId, 1);
                return updated > 0 ? Result.success("收藏成功") : Result.error("收藏失败");
            } else {
                // 创建新的收藏记录
                MemoryRecord newRecord = new MemoryRecord();
                newRecord.setUserId(userId);
                newRecord.setWordId(wordId);
                newRecord.setFavorites(1);
                newRecord.setReviewCount(0);
                newRecord.setNextReviewTime(java.util.Calendar.getInstance().getTime());
                newRecord.setIsMastered(0);
                
                int inserted = memoryRecordMapper.insertFavoriteStatus(newRecord);
                return inserted > 0 ? Result.success("收藏成功") : Result.error("收藏失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("收藏单词失败: " + e.getMessage());
        }
    }

    /**
     * 从收藏中移除单词
     * @param params 请求参数，包含userId和wordId
     * @return 操作结果
     */
    @PostMapping("/removeFavorite")
    public Result removeFavorite(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer wordId = params.get("wordId") instanceof Integer ? 
                            (Integer) params.get("wordId") : 
                            Integer.parseInt(params.get("wordId").toString());
            
            if (userId == null || userId.isEmpty() || wordId == null) {
                return Result.error("用户ID和单词ID不能为空");
            }
            
            // 更新收藏状态为0
            int updated = memoryRecordMapper.updateFavoritesStatus(userId, wordId, 0);
            return updated > 0 ? Result.success("移除成功") : Result.error("移除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("移除收藏失败: " + e.getMessage());
        }
    }

    /**
     * 检查单词是否已收藏
     * @param params 请求参数，包含userId和wordId
     * @return 收藏状态
     */
    @PostMapping("/checkFavorite")
    public Result checkFavorite(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer wordId = params.get("wordId") instanceof Integer ? 
                            (Integer) params.get("wordId") : 
                            Integer.parseInt(params.get("wordId").toString());
            
            if (userId == null || userId.isEmpty() || wordId == null) {
                return Result.error("用户ID和单词ID不能为空");
            }
            
            // 查询记录
            MemoryRecord record = memoryRecordMapper.selectByUserAndWord(userId, wordId);
            boolean isFavorite = record != null && record.getFavorites() != null && record.getFavorites() == 1;
            
            Map<String, Boolean> result = new HashMap<>();
            result.put("isFavorite", isFavorite);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查收藏状态失败: " + e.getMessage());
        }
    }
}