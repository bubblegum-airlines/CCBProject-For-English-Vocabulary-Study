package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordExample;
import com.wordlearning.WordCCB.entity.WordWithFavorite;
import com.wordlearning.WordCCB.service.WordService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * 单词控制器
 */
@RestController
@RequestMapping("/word")
public class WordController {
    
    private static final Logger log = LoggerFactory.getLogger(WordController.class);
    
    @Autowired
    private WordService wordService;
    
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
     * 根据等级获取单词列表
     */
    @GetMapping("/level")
    public Result<?> getWordsByLevel(@RequestParam int level, @RequestParam(defaultValue = "20") int limit) {
        try {
            List<Word> words = wordService.getWordsByLevel(level, limit);
            return Result.success(words);
        } catch (Exception e) {
            return Result.error("获取单词列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户未学习的单词
     */
    @GetMapping("/unlearned")
    public Result<?> getUnlearnedWords(@RequestHeader(name = "Authorization", required = false) String token, @RequestParam(defaultValue = "20") int limit) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            List<Word> words = wordService.getUnlearnedWords(userId, limit);
            return Result.success(words);
        } catch (Exception e) {
            return Result.error("获取未学习单词失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取单词详情
     */
    @GetMapping("/detail")
    public Result<?> getWordDetail(@RequestParam Integer wordId) {
        try {
            Word word = wordService.getWordDetail(wordId);
            return Result.success(word);
        } catch (Exception e) {
            return Result.error("获取单词详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据词库名称获取单词列表
     */
    @GetMapping("/category")
    public Result<?> getWordsByCategory(@RequestParam String categoryName, @RequestParam(defaultValue = "20") int limit) {
        try {
            List<Word> words = wordService.getWordsByCategory(categoryName, limit);
            return Result.success(words);
        } catch (Exception e) {
            return Result.error("获取词库单词失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户在指定词库中未学习的单词
     */
    @GetMapping("/unlearnedByCategory")
    public Result<?> getUnlearnedWordsByCategory(@RequestHeader(name = "Authorization", required = false) String token, 
                                                 @RequestParam String categoryName, 
                                                 @RequestParam(defaultValue = "20") int limit) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            List<Word> words = wordService.getUnlearnedWordsByCategory(userId, categoryName, limit);
            return Result.success(words);
        } catch (Exception e) {
            return Result.error("获取词库未学习单词失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据词库名称和单词ID获取单词详情
     */
    @GetMapping("/detailByCategory")
    public Result<?> getWordDetailByCategory(@RequestParam Integer wordId, @RequestParam String categoryName) {
        try {
            Word word = wordService.getWordDetailByCategory(wordId, categoryName);
            return Result.success(word);
        } catch (Exception e) {
            return Result.error("获取词库单词详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户在指定词库中未学习的单词，包含收藏状态
     */
    @GetMapping("/library/{libraryId}/unlearned")
    public Result<?> getUnlearnedWordsByLibrary(@PathVariable Long libraryId, 
                                              @RequestHeader(name = "Authorization", required = false) String token, 
                                              @RequestParam(defaultValue = "20") int limit) {
        try {
            String userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的token");
            }
            List<WordWithFavorite> words = wordService.getUnlearnedWordsWithFavoriteByLibrary(libraryId, userId, limit);
            return Result.success(words);
        } catch (Exception e) {
            return Result.error("获取词库未学习单词失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取单词例句
     */
    @GetMapping("/examples")
    public Result<?> getWordExamples(@RequestParam Integer wordId) {
        try {
            List<WordExample> examples = wordService.getWordExamples(wordId);
            return Result.success(examples);
        } catch (Exception e) {
            return Result.error("获取单词例句失败: " + e.getMessage());
        }
    }
}