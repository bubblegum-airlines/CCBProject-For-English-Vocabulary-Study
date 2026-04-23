package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordExample;
import com.wordlearning.WordCCB.entity.WordWithFavorite;
import com.wordlearning.WordCCB.entity.MemoryRecord;
import com.wordlearning.WordCCB.entity.User;
import com.wordlearning.WordCCB.mapper.WordMapper;
import com.wordlearning.WordCCB.mapper.MemoryRecordMapper;
import com.wordlearning.WordCCB.mapper.UserMapper;
import com.wordlearning.WordCCB.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 单词服务实现类
 */
@Service
@CacheConfig(cacheNames = "wordCache")
public class WordServiceImpl extends ServiceImpl<WordMapper, Word> implements WordService {
    
    @Autowired
    private WordMapper wordMapper;
    
    @Autowired
    private MemoryRecordMapper memoryRecordMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Override
    public List<Word> getWordsByLevel(int level, int limit) {
        // 由于没有selectByLevel方法，使用selectWordsByFrequency方法作为替代
        return wordMapper.selectWordsByFrequency((long)level, limit);
    }
    
    @Override
    public List<Word> getUnlearnedWords(String userId, int limit) {
        // 获取用户信息，使用用户的当前选择词库ID
        User user = userMapper.selectById(userId);
        if (user == null || user.getCurrentCategoryId() == null) {
            // 如果用户不存在或未选择词库，返回空列表
            return new ArrayList<>();
        }
        return wordMapper.selectUnlearnedWordsByLibrary(user.getCurrentCategoryId(), userId, limit);
    }
    
    @Override
    @Cacheable(key = "'wordDetail:' + #wordId")
    public Word getWordDetail(Integer wordId) {
        return this.getById(wordId);
    }
    
    @Override
    public List<Word> getWordsByCategory(String categoryName, int limit) {
        // 使用selectWordsByFrequency方法作为替代
        return wordMapper.selectWordsByFrequency(1L, limit);
    }
    
    @Override
    public List<Word> getUnlearnedWordsByCategory(String userId, String categoryName, int limit) {
        // 使用selectUnlearnedWordsByLibrary方法作为替代
        return wordMapper.selectUnlearnedWordsByLibrary(1L, userId, limit);
    }
    
    @Override
    @Cacheable(key = "'wordDetailByCategory:' + #wordId + ':' + #categoryName")
    public Word getWordDetailByCategory(Integer wordId, String categoryName) {
        // 直接返回单词详情
        return this.getById(wordId);
    }
    
    @Override
    public List<Word> getUnlearnedWordsByLibrary(Long libraryId, String userId, int limit) {
        // 获取用户在指定词库中未学习的单词
        return wordMapper.selectUnlearnedWordsByLibrary(libraryId, userId, limit);
    }
    
    @Override
    public List<WordWithFavorite> getUnlearnedWordsWithFavoriteByLibrary(Long libraryId, String userId, int limit) {
        // 获取用户在指定词库中未学习的单词ID列表
        List<Word> words = wordMapper.selectUnlearnedWordsByLibrary(libraryId, userId, limit);
        List<WordWithFavorite> result = new ArrayList<>();
        
        // 为每个单词添加收藏状态
        for (Word word : words) {
            // 直接使用当前对象的getWordDetail方法，确保缓存生效
            Word wordDetail = this.getById(word.getId());
            
            // 手动将单词详情写入Redis缓存
            String cacheKey = "wordCache::wordDetail:" + word.getId();
            redisTemplate.opsForValue().set(cacheKey, wordDetail, Duration.ofHours(1));
            
            WordWithFavorite wordWithFavorite = new WordWithFavorite();
            // 复制Word属性到WordWithFavorite
            wordWithFavorite.setId(wordDetail.getId());
            wordWithFavorite.setWord(wordDetail.getWord());
            wordWithFavorite.setPhonetic(wordDetail.getPhonetic());
            wordWithFavorite.setDefinition(wordDetail.getDefinition());
            wordWithFavorite.setTranslation(wordDetail.getTranslation());
            wordWithFavorite.setPos(wordDetail.getPos());
            wordWithFavorite.setCollins(wordDetail.getCollins());
            wordWithFavorite.setOxford(wordDetail.getOxford());
            wordWithFavorite.setTag(wordDetail.getTag());
            wordWithFavorite.setBnc(wordDetail.getBnc());
            wordWithFavorite.setFrq(wordDetail.getFrq());
            wordWithFavorite.setExchange(wordDetail.getExchange());
            wordWithFavorite.setDetail(wordDetail.getDetail());
            wordWithFavorite.setAudio(wordDetail.getAudio());
            
            // 查询收藏状态
            QueryWrapper<MemoryRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("word_id", wordDetail.getId());
            MemoryRecord memoryRecord = memoryRecordMapper.selectOne(queryWrapper);
            
            // 设置收藏状态，默认为0（未收藏）
            if (memoryRecord != null) {
                wordWithFavorite.setFavorites(memoryRecord.getFavorites() != null ? memoryRecord.getFavorites() : 0);
                wordWithFavorite.setPhase(memoryRecord.getReviewCount() != null ? memoryRecord.getReviewCount() : 0);
                wordWithFavorite.setIsMastered(memoryRecord.getIsMastered() != null ? memoryRecord.getIsMastered() : 0);
            } else {
                wordWithFavorite.setFavorites(0);
                wordWithFavorite.setPhase(0);
                wordWithFavorite.setIsMastered(0);
            }
            
            result.add(wordWithFavorite);
        }
        
        return result;
    }
    
    @Override
    @Cacheable(key = "'wordExamples:' + #wordId")
    public List<WordExample> getWordExamples(Integer wordId) {
        return wordMapper.selectExamplesByWordId(wordId);
    }
}