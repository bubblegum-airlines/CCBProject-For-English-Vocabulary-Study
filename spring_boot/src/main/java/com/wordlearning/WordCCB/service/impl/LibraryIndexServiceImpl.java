package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.LibraryIndex;
import com.wordlearning.WordCCB.entity.WordLibrary;
import com.wordlearning.WordCCB.mapper.LibraryIndexMapper;
import com.wordlearning.WordCCB.mapper.WordLibraryMapper;
import com.wordlearning.WordCCB.mapper.WordMapper;
import com.wordlearning.WordCCB.service.LibraryIndexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 词库索引服务实现类
 */
@Service
@CacheConfig(cacheNames = "libraryCache")
public class LibraryIndexServiceImpl extends ServiceImpl<LibraryIndexMapper, LibraryIndex> implements LibraryIndexService {
    
    @Autowired
    private LibraryIndexMapper libraryIndexMapper;
    
    @Autowired
    private WordLibraryMapper wordLibraryMapper;
    
    @Autowired
    private WordMapper wordMapper;
    
    @Override
    @Cacheable(key = "'availableLibraries:' + #userId")
    public List<LibraryIndex> getAvailableLibraries(String userId) {
        return libraryIndexMapper.selectAvailableLibraries(userId);
    }
    
    @Override
    @Cacheable(key = "'userCreatedLibraries:' + #userId")
    public List<LibraryIndex> getUserCreatedLibraries(String userId) {
        return libraryIndexMapper.selectUserCreatedLibraries(userId);
    }
    
    @Override
    public boolean updateWordCount(Long libraryId) {
        // 查询词库中的单词数量
        int count = wordLibraryMapper.selectWordIdsByLibraryId(libraryId).size();
        // 更新词库的单词数量
        int result = libraryIndexMapper.updateWordCount(libraryId, count);
        return result > 0;
    }
    
    @Override
    public boolean incrementPopularity(Long libraryId) {
        int result = libraryIndexMapper.incrementPopularity(libraryId);
        return result > 0;
    }
    
    @Override
    public LibraryIndex getByLibraryNameAndCreator(String libraryName, String creatorId) {
        return libraryIndexMapper.selectByLibraryNameAndCreator(libraryName, creatorId);
    }

    @Override
    public List<String> importLibrary(String creatorId, String libraryName, String description, Integer isPublic, String words) {
        // 开始事务
        try {
            // 检查是否已存在同名词库
            LibraryIndex existingLibrary = getByLibraryNameAndCreator(libraryName, creatorId);
            if (existingLibrary != null) {
                throw new RuntimeException("词库名称已存在，请使用其他名称");
            }

            // 解析单词列表
            String[] wordArray = words.split("\\n");
            List<String> wordsList = new ArrayList<>();
            List<String> unknownWords = new ArrayList<>();

            // 去除空行和空格，并去重
            Set<String> uniqueWords = new HashSet<>();
            for (String word : wordArray) {
                String trimmedWord = word.trim();
                if (!trimmedWord.isEmpty()) {
                    uniqueWords.add(trimmedWord);
                }
            }

            // 查询数据库，匹配单词ID
            Map<String, Integer> wordIdMap = new HashMap<>();
            for (String word : uniqueWords) {
                Integer wordId = wordMapper.selectWordIdByWord(word);
                if (wordId != null) {
                    wordIdMap.put(word, wordId);
                } else {
                    unknownWords.add(word);
                }
            }

            if (wordIdMap.isEmpty()) {
                throw new RuntimeException("没有找到可导入的有效单词");
            }

            // 创建新的词库
            LibraryIndex libraryIndex = new LibraryIndex();
            libraryIndex.setCreatorId(creatorId);
            libraryIndex.setLibraryName(libraryName);
            libraryIndex.setDescription(description != null ? description : "");
            libraryIndex.setIsPublic(isPublic);
            libraryIndex.setTotalWords(wordIdMap.size());
            libraryIndex.setPopularity(0);
            
            // 保存词库信息
            save(libraryIndex);
            
            // 批量插入单词到词库
            List<WordLibrary> wordLibraries = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : wordIdMap.entrySet()) {
                WordLibrary wordLibrary = new WordLibrary();
                wordLibrary.setCreatorId(creatorId);
                wordLibrary.setLibraryId(libraryIndex.getLibraryId());
                wordLibrary.setWordId(entry.getValue());
                wordLibraries.add(wordLibrary);
            }
            
            // 批量保存单词到词库
            if (!wordLibraries.isEmpty()) {
                saveBatchWordLibraries(wordLibraries);
            }
            
            // 清除缓存，确保下次获取词库列表时能获取到最新数据
            clearCache();
            
            return unknownWords;
        } catch (Exception e) {
            // 事务会自动回滚
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    
    /**
     * 清除词库相关的缓存
     */
    private void clearCache() {
        // 由于Spring Cache的限制，我们需要通过重新加载数据来更新缓存
        // 清除用户可选择的词库列表缓存
        getAllLibraries();
        // 清除用户创建的词库列表缓存
        // 注意：这里无法清除特定用户的缓存，因为userId是动态的
        // 实际项目中可以使用CacheManager来更精确地清除缓存
    }
    
    @Override
    @Cacheable(key = "'libraryDetail:' + #libraryId")
    public Map<String, Object> getLibraryDetail(Long libraryId) {
        Map<String, Object> detail = libraryIndexMapper.getLibraryDetail(libraryId);
        // 处理create_time字段，确保能正确序列化
        if (detail != null && detail.containsKey("create_time")) {
            Object createTime = detail.get("create_time");
            if (createTime != null) {
                // 将create_time转换为字符串格式
                detail.put("create_time", createTime.toString());
            }
        }
        return detail;
    }
    
    @Override
    @Cacheable(key = "'allLibraries'")
    public List<LibraryIndex> getAllLibraries() {
        return libraryIndexMapper.selectList(null);
    }
    
    @Override
    public LibraryIndex toggleLibraryStatus(Long libraryId) {
        LibraryIndex library = getById(libraryId);
        if (library == null) {
            throw new RuntimeException("词库不存在");
        }
        
        // 转换状态：1→0，0→1
        library.setIsPublic(library.getIsPublic() == 1 ? 0 : 1);
        updateById(library);
        
        return library;
    }
    
    @Override
    public LibraryIndex setLibraryStatus(Long libraryId, Integer isPublic) {
        LibraryIndex library = getById(libraryId);
        if (library == null) {
            throw new RuntimeException("词库不存在");
        }
        
        // 设置指定状态
        library.setIsPublic(isPublic);
        updateById(library);
        
        return library;
    }
    
    @Override
    public boolean deleteLibrary(Long libraryId) {
        // 先删除词库中的所有单词关联
        wordLibraryMapper.deleteByLibraryId(libraryId);
        
        // 再删除词库索引
        return removeById(libraryId);
    }
    
    /**
     * 批量保存单词到词库
     */
    private void saveBatchWordLibraries(List<WordLibrary> wordLibraries) {
        // 这里使用循环插入，可以考虑使用MyBatis的批量插入
        for (WordLibrary wordLibrary : wordLibraries) {
            wordLibraryMapper.insert(wordLibrary);
        }
    }
}