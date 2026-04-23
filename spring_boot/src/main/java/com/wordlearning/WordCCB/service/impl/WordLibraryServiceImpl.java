package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.Word;
import com.wordlearning.WordCCB.entity.WordLibrary;
import com.wordlearning.WordCCB.mapper.WordLibraryMapper;
import com.wordlearning.WordCCB.mapper.WordMapper;
import com.wordlearning.WordCCB.service.WordLibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 词库服务实现类
 */
@Service
@CacheConfig(cacheNames = "wordLibraryCache")
public class WordLibraryServiceImpl extends ServiceImpl<WordLibraryMapper, WordLibrary> implements WordLibraryService {
    
    @Autowired
    private WordLibraryMapper wordLibraryMapper;
    
    @Autowired
    private WordMapper wordMapper;
    
    @Override
    @Cacheable(key = "'wordsByLibrary:' + #libraryId")
    public List<Word> getWordsByLibraryId(Long libraryId) {
        return wordMapper.selectByLibraryId(libraryId, -1); // -1表示不限制数量，获取所有单词
    }
    
    @Override
    @Cacheable(key = "'learnedCount:' + #userId + ':' + #libraryId")
    public int getLearnedCountByUserAndLibrary(String userId, Long libraryId) {
        return wordLibraryMapper.selectLearnedCountByUserAndLibrary(userId, libraryId);
    }
    
    @Override
    public List<Word> getUnlearnedWords(String userId, Long libraryId, int limit) {
        return wordMapper.selectUnlearnedWordsByLibrary(libraryId, userId, limit);
    }
    
    @Override
    public boolean removeWordFromLibrary(Long libraryId, Integer wordId) {
        int result = wordLibraryMapper.deleteByLibraryAndWord(libraryId, wordId);
        return result > 0;
    }
    
    @Override
    public boolean addWordToLibrary(Long libraryId, Integer wordId, String creatorId) {
        // 创建WordLibrary对象并设置字段（通过构造函数或直接映射）
        return wordLibraryMapper.insertWordToLibrary(creatorId, libraryId, wordId) > 0;
    }
    
    @Override
    @Cacheable(key = "'wordCount:' + #libraryId")
    public int getWordCount(Long libraryId) {
        List<Integer> wordIds = wordLibraryMapper.selectWordIdsByLibraryId(libraryId);
        return wordIds != null ? wordIds.size() : 0;
    }
}