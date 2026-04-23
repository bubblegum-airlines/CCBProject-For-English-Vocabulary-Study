package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.wordlearning.WordCCB.entity.DateRecord;
import com.wordlearning.WordCCB.entity.MemoryRecord;
import java.util.Date;
import com.wordlearning.WordCCB.entity.User;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordWithFavorite;
import com.wordlearning.WordCCB.mapper.DateRecordMapper;
import com.wordlearning.WordCCB.service.DateRecordService;
import com.wordlearning.WordCCB.mapper.MemoryRecordMapper;
import com.wordlearning.WordCCB.mapper.UserMapper;
import com.wordlearning.WordCCB.mapper.WordMapper;
import com.wordlearning.WordCCB.service.MemoryRecordService;
import com.wordlearning.WordCCB.service.WordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 记忆记录服务实现类
 */
@Service
public class MemoryRecordServiceImpl extends ServiceImpl<MemoryRecordMapper, MemoryRecord> implements MemoryRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(MemoryRecordServiceImpl.class);
    
    @Autowired
    private MemoryRecordMapper memoryRecordMapper;
    
    @Autowired
    private WordMapper wordMapper;
    
    @Autowired
    private DateRecordMapper dateRecordMapper;
    
    @Autowired
    private DateRecordService dateRecordService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WordService wordService;
    
    @Override
    public List<MemoryRecord> getReviewWords(String userId) {
        logger.info("getReviewWords called with userId: {}", userId);
        List<MemoryRecord> result = memoryRecordMapper.selectReviewWords(userId);
        logger.info("getReviewWords returned {} records", result != null ? result.size() : 0);
        return result;
    }
    
    @Override
    public void recordLearning(MemoryRecord record) {
        logger.info("recordLearning called with record: {}", record);
        try {
            // 使用UTC时间
            Date now = new Date();
            record.setCreateTime(now);
            record.setUpdateTime(now);
            
            // 如果reviewCount为空，设置默认值0（初始学习阶段）
            if (record.getReviewCount() == null) {
                record.setReviewCount(0);
                logger.info("ReviewCount is null, set to default 0");
            }
            
            // 如果eFactor为空，设置默认值2.5
            if (record.getEFactor() == null) {
                record.setEFactor(2.5);
                logger.info("EFactor is null, set to default 2.5");
            }
            
            // 设置默认的下次复习时间（根据SM-2算法计算）
            if (record.getNextReviewTime() == null) {
                // 初始学习，默认1天后复习
                long delay = 1 * 24 * 60 * 60 * 1000;
                record.setNextReviewTime(new Date(now.getTime() + delay));
                logger.info("nextReviewTime is null, set to: {}", record.getNextReviewTime());
            }
            
            // 设置掌握状态：只有reviewCount >= 6才标记为已掌握
            if (record.getIsMastered() == null) {
                record.setIsMastered(record.getReviewCount() >= 6 ? 1 : 0);
                logger.info("isMastered is null, set to: {}", record.getIsMastered());
            }
            
            // 确保wordId是整数类型
            Integer wordId = record.getWordId();
            if (wordId == null) {
                logger.error("wordId cannot be null");
                throw new IllegalArgumentException("wordId cannot be null");
            }
            
            // 保存记录
            this.save(record);
            logger.info("Memory record saved successfully for userId={}, wordId={}", record.getUserId(), wordId);
        } catch (Exception e) {
            logger.error("Error recording learning: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public void updateReviewStatus(MemoryRecord record) {
        logger.info("updateReviewStatus called with record: {}", record);
        try {
            // 使用UTC时间
            Date now = new Date();
            
            // 确保wordId是整数类型
            Integer wordId = record.getWordId();
            if (wordId == null) {
                logger.error("wordId cannot be null");
                throw new IllegalArgumentException("wordId cannot be null");
            }
            
            // 转换为字符串以匹配Mapper接口的参数类型
            String wordIdStr = wordId.toString();
            
            // 获取当前记忆记录
            MemoryRecord currentRecord = memoryRecordMapper.selectByUserAndWord(record.getUserId(), wordId);
            
            int reviewCount;
            double eFactor;
            int quality = record.getQuality() != null ? record.getQuality() : 3; // 默认质量评分3
            
            if (currentRecord != null) {
                // 存在记录，更新
                reviewCount = currentRecord.getReviewCount() != null ? currentRecord.getReviewCount() : 0;
                eFactor = currentRecord.getEFactor() != null ? currentRecord.getEFactor() : 2.5;
                
                // 计算新的eFactor (SM-2算法)
                double newEFactor = eFactor + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
                newEFactor = Math.max(1.3, newEFactor); // 确保eFactor不低于1.3
                newEFactor = Math.min(5.0, newEFactor); // 确保eFactor不高于5.0
                
                // 计算下次复习间隔
                long interval;
                if (reviewCount == 0) {
                    interval = 1; // 第一次复习，1天后
                } else if (reviewCount == 1) {
                    interval = 6; // 第二次复习，6天后
                } else {
                    // SM-2算法：第n次复习的间隔 = 第(n-1)次复习的间隔 * eFactor
                    // 我们从6天开始（第二次复习的间隔），然后每次乘以eFactor
                    double baseInterval = 6.0;
                    for (int i = 2; i <= reviewCount; i++) {
                        baseInterval = baseInterval * newEFactor;
                    }
                    interval = Math.max(1, Math.round(baseInterval)); // 确保至少1天
                }
                
                // 质量评分小于3，重置间隔为1天
                if (quality < 3) {
                    interval = 1;
                    newEFactor = Math.max(1.3, eFactor - 0.2); // 难度降低
                }
                
                // 计算下次复习时间
                Date nextReviewTime = new Date(now.getTime() + interval * 24 * 60 * 60 * 1000);
                
                // 增加复习次数
                reviewCount++;
                
                logger.info("SM-2 Algorithm: userId={}, wordId={}, quality={}, oldEFactor={}, newEFactor={}, reviewCount={}, interval={} days", 
                        record.getUserId(), wordId, quality, eFactor, newEFactor, reviewCount, interval);
                
                // 调用mapper方法更新状态
                if (memoryRecordMapper.updateMemoryStatus(
                        record.getUserId(), 
                        wordIdStr, 
                        reviewCount, 
                        newEFactor, 
                        nextReviewTime) == 0) {
                    logger.error("Failed to update memory status");
                } else {
                    logger.info("Memory status updated successfully with SM-2 algorithm");
                }
            } else {
                // 不存在记录，创建新记录
                logger.info("No existing record, inserting new record");
                reviewCount = 1;
                eFactor = 2.5;
                
                // 计算下次复习时间（默认1天后）
                Date nextReviewTime = new Date(now.getTime() + 24 * 60 * 60 * 1000);
                
                record.setReviewCount(reviewCount);
                record.setEFactor(eFactor);
                record.setNextReviewTime(nextReviewTime);
                record.setIsMastered(0); // 默认未掌握
                record.setCreateTime(now);
                record.setUpdateTime(now);
                
                this.save(record);
                logger.info("New memory record inserted successfully");
            }
        } catch (Exception e) {
            logger.error("Error updating review status: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public int getLearnedWordCount(String userId) {
        logger.info("getLearnedWordCount called with userId: {}", userId);
        int count = memoryRecordMapper.selectLearnedWordCount(userId);
        logger.info("getLearnedWordCount returned: {}", count);
        
        // 更新用户表的 currentLearnedCount 字段
        try {
            User user = userMapper.selectByUserId(userId);
            if (user != null) {
                user.setCurrentLearnedCount(count);
                userMapper.updateById(user);
                logger.info("Updated currentLearnedCount for userId={} to {}", userId, count);
            }
        } catch (Exception e) {
            logger.error("Error updating currentLearnedCount for userId={}: {}", userId, e.getMessage(), e);
        }
        
        return count;
    }
    
    @Override
    public int getTodayLearnedCount(String userId) {
        logger.info("getTodayLearnedCount called with userId: {}", userId);
        int count = memoryRecordMapper.selectTodayLearnedCount(userId);
        logger.info("getTodayLearnedCount returned: {}", count);
        return count;
    }
    
    @Override
    public int getWeekLearnedCount(String userId) {
        logger.info("getWeekLearnedCount called with userId: {}", userId);
        int count = memoryRecordMapper.selectWeekLearnedCount(userId);
        logger.info("getWeekLearnedCount returned: {}", count);
        return count;
    }
    
    @Override
    public int getMasteredWordCount(String userId) {
        logger.info("getMasteredWordCount called with userId: {}", userId);
        int count = memoryRecordMapper.selectMasteredWordCount(userId);
        logger.info("getMasteredWordCount returned: {}", count);
        return count;
    }
    
    /**
     * 获取今日学习时长
     */
    private int getTodayLearningTime(String userId) {
        logger.info("getTodayLearningTime called with userId: {}", userId);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        
        DateRecord record = dateRecordMapper.selectByUserAndDate(userId, today);
        int learningTime = record != null && record.getLearningTime() != null ? record.getLearningTime() : 0;
        logger.info("getTodayLearningTime returned: {}", learningTime);
        return learningTime;
    }
    
    /**
     * 获取用户总学习时长
     */
    private int getTotalLearningTime(String userId) {
        logger.info("getTotalLearningTime called with userId: {}", userId);
        try {
            // 查询用户统计信息
            DateRecord stats = dateRecordMapper.selectUserStatistics(userId);
            // 兼容learningTime和totalLearningTime字段
            int totalLearningTime = 0;
            if (stats != null) {
                if (stats.getTotalLearningTime() != null) {
                    totalLearningTime = stats.getTotalLearningTime();
                } else if (stats.getLearningTime() != null) {
                    totalLearningTime = stats.getLearningTime();
                }
            }
            logger.info("getTotalLearningTime returned: {}", totalLearningTime);
            return totalLearningTime;
        } catch (Exception e) {
            logger.error("Error getting total learning time for userId={}: {}", userId, e.getMessage(), e);
            return 0;
        }
    }
    
    @Override
    public HashMap<String, Integer> getLearningStats(String userId) {
        logger.info("getLearningStats called with userId: {}", userId);
        HashMap<String, Integer> stats = new HashMap<>();
        
        // 获取各种统计数据
        int todayCount = getTodayLearnedCount(userId);
        int weekCount = getWeekLearnedCount(userId);
        int masteredCount = getMasteredWordCount(userId);
        int totalCount = getLearnedWordCount(userId);
        
        // 获取学习时长统计
        int todayLearningTime = getTodayLearningTime(userId);
        int totalLearningTime = getTotalLearningTime(userId);
        
        // 存入HashMap
        stats.put("todayLearned", todayCount);
        stats.put("weekLearned", weekCount);
        stats.put("mastered", masteredCount);
        stats.put("totalLearned", totalCount);
        stats.put("todayLearningTime", todayLearningTime);
        stats.put("totalLearningTime", totalLearningTime);
        
        // 更新用户表的 totalLearningTime 字段
        try {
            User user = userMapper.selectByUserId(userId);
            if (user != null) {
                user.setTotalLearningTime(totalLearningTime);
                // 同时更新 currentLearnedCount 字段（如果需要）
                // user.setCurrentLearnedCount(totalCount);
                userMapper.updateById(user);
                logger.info("Updated totalLearningTime for userId={} to {}", userId, totalLearningTime);
            }
        } catch (Exception e) {
            logger.error("Error updating totalLearningTime for userId={}: {}", userId, e.getMessage(), e);
        }
        
        logger.info("getLearningStats returned: {}", stats);
        return stats;
    }
    
    @Override
    public List<HashMap<String, Object>> getWeekStats(String userId) {
        logger.info("getWeekStats called with userId: {}", userId);
        
        // 从数据库获取过去7天的学习记录
        List<HashMap<String, Object>> weekStats = new ArrayList<>();
        
        try {
            // 获取当前日期
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            // 生成过去7天的日期和统计数据
            for (int i = 6; i >= 0; i--) {
                // 计算日期（从6天前到今天）
                Calendar tempCal = Calendar.getInstance();
                tempCal.add(Calendar.DAY_OF_MONTH, -i);
                String dateStr = sdf.format(tempCal.getTime());
                String dayOfWeek = getDayOfWeek(tempCal.get(Calendar.DAY_OF_WEEK));
                
                // 从memory_record表查询当天的学习记录数量
                int learnCount = memoryRecordMapper.selectDayLearnedCount(userId, dateStr);
                
                // 学习时长暂时从date_record表获取（如果有的话）
                DateRecord dateRecord = dateRecordMapper.selectByUserAndDate(userId, dateStr);
                int learningTime = dateRecord != null && dateRecord.getLearningTime() != null ? dateRecord.getLearningTime() : 0;
                
                // 创建统计对象
                HashMap<String, Object> dayStats = new HashMap<>();
                dayStats.put("day", dayOfWeek);
                dayStats.put("date", dateStr);
                dayStats.put("learnCount", learnCount);
                dayStats.put("learningTime", learningTime);
                
                weekStats.add(dayStats);
            }
            
            logger.info("getWeekStats returned: {}", weekStats);
        } catch (Exception e) {
            logger.error("Error in getWeekStats: {}", e.getMessage(), e);
        }
        
        return weekStats;
    }
    
    // 获取星期几的中文表示
    private String getDayOfWeek(int dayOfWeek) {
        switch (dayOfWeek) {
            case java.util.Calendar.SUNDAY: return "周日";
            case java.util.Calendar.MONDAY: return "周一";
            case java.util.Calendar.TUESDAY: return "周二";
            case java.util.Calendar.WEDNESDAY: return "周三";
            case java.util.Calendar.THURSDAY: return "周四";
            case java.util.Calendar.FRIDAY: return "周五";
            case java.util.Calendar.SATURDAY: return "周六";
            default: return "";
        }
    }
    
    @Override
    public List<WordWithFavorite> getReviewWordsWithFavorite(String userId) {
        List<WordWithFavorite> result = new ArrayList<>();
        
        try {
            logger.info("开始获取复习单词: userId = {}", userId);
            
            // 参数验证
            if (userId == null || userId.isEmpty()) {
                logger.error("用户ID为空");
                return result;
            }
            
            // 获取用户信息
            User user = userMapper.selectByUserId(userId);
            if (user == null) {
                logger.error("用户不存在: userId = {}", userId);
                return result;
            }
            
            // 获取用户当前词库ID
            Long currentCategoryId = user.getCurrentCategoryId();
            List<MemoryRecord> records = new ArrayList<>();
            
            // 首先尝试查询所有词库的复习单词，确保功能可用
            logger.info("尝试查询所有词库的复习单词: userId = {}", userId);
            records = memoryRecordMapper.selectReviewWords(userId);
            logger.info("所有词库查询结果: 找到 {} 条记录", records.size());
            
            // 如果按所有词库查询没有结果，尝试按词库ID查询（如果有）
            if (records.isEmpty() && currentCategoryId != null && currentCategoryId > 0) {
                logger.info("按所有词库查询无结果，尝试按指定词库查询: currentCategoryId = {}", currentCategoryId);
                records = memoryRecordMapper.selectReviewWordsByCategory(userId, currentCategoryId);
                logger.info("按指定词库查询结果: 找到 {} 条记录", records.size());
            } else if (currentCategoryId != null && currentCategoryId > 0) {
                // 如果用户已选择词库且有结果，记录词库信息
                logger.info("用户已选择词库: currentCategoryId = {}", currentCategoryId);
            } else {
                logger.warn("用户未选择词库或词库ID无效: currentCategoryId = {}", currentCategoryId);
            }
            
            // 如果没有需要复习的单词，记录详细日志
            if (records == null || records.isEmpty()) {
                logger.info("没有需要复习的单词: userId = {}, currentCategoryId = {}", userId, currentCategoryId);
                return result;
            }
            
            logger.info("成功获取到 {} 条需要复习的记忆记录", records.size());
            
            // 为每个记录获取对应的单词信息，并创建WordWithFavorite对象
            for (MemoryRecord record : records) {
                Integer wordId = record.getWordId();
                if (wordId != null) {
                    // 使用WordService获取单词详情，利用已配置的缓存
                    Word word = wordService.getWordDetail(wordId);
                    if (word != null) {
                        WordWithFavorite wordWithFavorite = new WordWithFavorite();
                        
                        // 复制Word属性到WordWithFavorite
                        wordWithFavorite.setId(word.getId());
                        wordWithFavorite.setWord(word.getWord());
                        wordWithFavorite.setPhonetic(word.getPhonetic());
                        wordWithFavorite.setDefinition(word.getDefinition());
                        wordWithFavorite.setTranslation(word.getTranslation());
                        wordWithFavorite.setPos(word.getPos());
                        wordWithFavorite.setCollins(word.getCollins());
                        wordWithFavorite.setOxford(word.getOxford());
                        wordWithFavorite.setTag(word.getTag());
                        wordWithFavorite.setBnc(word.getBnc());
                        wordWithFavorite.setFrq(word.getFrq());
                        wordWithFavorite.setExchange(word.getExchange());
                        wordWithFavorite.setDetail(word.getDetail());
                        wordWithFavorite.setAudio(word.getAudio());
                        
                        // 设置收藏状态、记忆阶段和掌握状态
                        wordWithFavorite.setFavorites(record.getFavorites() != null ? record.getFavorites() : 0);
                        wordWithFavorite.setPhase(record.getReviewCount() != null ? record.getReviewCount() : 0);
                        wordWithFavorite.setIsMastered(record.getIsMastered() != null ? record.getIsMastered() : 0);
                        
                        result.add(wordWithFavorite);
                    }
                }
            }
            
            logger.info("getReviewWordsWithFavorite returned {} WordWithFavorite objects", result.size());
            return result;
        } catch (Exception e) {
            logger.error("Error in getReviewWordsWithFavorite: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public void recordLearningTime(String userId, int learnCount, int reviewCount, int learningTime) {
        // 调用DateRecordService更新学习记录，包括时长
        dateRecordService.updateTodayRecord(userId, learnCount, reviewCount, learningTime);
        
        // 更新总学习时长，累加学习时长到总时长中
        try {
            DateRecord stats = dateRecordMapper.selectUserStatistics(userId);
            if (stats == null) {
                // 如果统计记录不存在，创建一个新的
                stats = new DateRecord();
                stats.setUserId(userId);
                stats.setTotalLearningTime(learningTime);
                // 插入新记录
                dateRecordMapper.insert(stats);
            } else {
                // 如果存在，更新总学习时长
                int currentTotalTime = stats.getTotalLearningTime() != null ? stats.getTotalLearningTime() : 0;
                stats.setTotalLearningTime(currentTotalTime + learningTime);
                // 更新记录
                dateRecordMapper.updateById(stats);
            }
            logger.info("Updated total learning time for userId={} by {} minutes. New total: {}", 
                        userId, learningTime, stats.getTotalLearningTime());
        } catch (Exception e) {
            logger.error("Error updating total learning time for userId={}: {}", userId, e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateFavoriteStatus(String userId, String wordId, Integer favorites) {
        logger.info("updateFavoriteStatus called with userId={}, wordId={}, favorites={}", userId, wordId, favorites);
        
        try {
            // 参数校验
            if (userId == null || wordId == null || favorites == null) {
                logger.error("Invalid parameters: userId, wordId, and favorites cannot be null");
                return false;
            }
            
            // 尝试将wordId转换为Integer
            Integer intWordId;
            try {
                intWordId = Integer.parseInt(wordId);
            } catch (NumberFormatException e) {
                logger.error("Invalid wordId format: {}", wordId);
                return false;
            }
            
            // 构建查询条件
            QueryWrapper<MemoryRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("word_id", wordId);
            
            // 查找是否存在对应的记录
            MemoryRecord record = memoryRecordMapper.selectOne(queryWrapper);
            
            if (record != null) {
                // 更新现有记录的收藏状态
                UpdateWrapper<MemoryRecord> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("user_id", userId);
                updateWrapper.eq("word_id", wordId);
                updateWrapper.set("favorites", favorites);
                updateWrapper.set("update_time", new Date());
                
                int updatedRows = memoryRecordMapper.update(null, updateWrapper);
                logger.info("Updated favorite status for existing record: {} rows updated", updatedRows);
                return updatedRows > 0;
            } else {
                // 如果记录不存在，创建新记录
                record = new MemoryRecord();
                record.setUserId(userId);
                record.setWordId(intWordId); // 使用Integer类型的wordId
                record.setFavorites(favorites);
                record.setReviewCount(0); // 默认复习次数
                record.setIsMastered(0); // 默认未掌握
                record.setCreateTime(new Date());
                record.setUpdateTime(new Date());
                record.setNextReviewTime(new Date()); // 设置一个默认的下次复习时间
                
                boolean saved = this.save(record);
                logger.info("Created new memory record for favorite status: {}", saved);
                return saved;
            }
        } catch (Exception e) {
            logger.error("Error updating favorite status: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public int getAllLearnedWordCount() {
        logger.info("getAllLearnedWordCount called");
        try {
            // 获取所有用户已学习的单词数量总和
            int totalLearnedWords = memoryRecordMapper.selectTotalLearnedWordCount();
            logger.info("getAllLearnedWordCount returned: {}", totalLearnedWords);
            return totalLearnedWords;
        } catch (Exception e) {
            logger.error("Error getting all learned word count: {}", e.getMessage(), e);
            return 0;
        }
    }
}