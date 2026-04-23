package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.LibraryIndex;

import java.util.List;
import java.util.Map;

/**
 * 词库索引服务接口
 */
public interface LibraryIndexService extends IService<LibraryIndex> {
    
    /**
     * 查询用户可选择的词库列表
     * @param userId 用户ID
     * @return 词库列表
     */
    List<LibraryIndex> getAvailableLibraries(String userId);
    
    /**
     * 查询用户自己创建的词库列表
     * @param userId 用户ID
     * @return 词库列表
     */
    List<LibraryIndex> getUserCreatedLibraries(String userId);
    
    /**
     * 更新词库的单词数量
     * @param libraryId 词库ID
     * @return 更新是否成功
     */
    boolean updateWordCount(Long libraryId);
    
    /**
     * 增加词库的热门程度计数
     * @param libraryId 词库ID
     * @return 更新是否成功
     */
    boolean incrementPopularity(Long libraryId);
    
    /**
     * 根据词库名和创建者ID查询词库
     * @param libraryName 词库名
     * @param creatorId 创建者ID
     * @return 词库信息
     */
    LibraryIndex getByLibraryNameAndCreator(String libraryName, String creatorId);

    /**
     * 导入词库
     * @param creatorId 创建者ID
     * @param libraryName 词库名称
     * @param description 词库描述
     * @param isPublic 是否公开(1=公开,0=私有)
     * @param words 单词列表字符串(换行分隔)
     * @return 无法识别的单词列表
     */
    List<String> importLibrary(String creatorId, String libraryName, String description, Integer isPublic, String words);
    
    /**
     * 获取词库详情，包括词库基本信息、创建者信息和统计信息
     * @param libraryId 词库ID
     * @return 词库详情信息
     */
    Map<String, Object> getLibraryDetail(Long libraryId);
    
    /**
     * 获取所有词库列表（管理员用）
     * @return 所有词库列表
     */
    List<LibraryIndex> getAllLibraries();
    
    /**
     * 转换词库的公开/私有状态
     * @param libraryId 词库ID
     * @return 转换后的词库信息
     */
    LibraryIndex toggleLibraryStatus(Long libraryId);
    
    /**
     * 设置词库的公开/私有状态
     * @param libraryId 词库ID
     * @param isPublic 0表示私有，1表示公开
     * @return 设置后的词库信息
     */
    LibraryIndex setLibraryStatus(Long libraryId, Integer isPublic);
    
    /**
     * 删除词库
     * @param libraryId 词库ID
     * @return 是否删除成功
     */
    boolean deleteLibrary(Long libraryId);
}