package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.LibraryIndex;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 词库索引Mapper接口
 */
@Mapper
public interface LibraryIndexMapper extends BaseMapper<LibraryIndex> {

    /**
     * 查询用户可选择的词库列表
     * 包括：官方词库 + 自己创建的私有词库 + 他人公开的词库
     * @param userId 用户ID
     * @return 词库列表
     */
    List<LibraryIndex> selectAvailableLibraries(@Param("userId") String userId);

    /**
     * 查询用户自己创建的词库列表
     * @param userId 用户ID
     * @return 词库列表
     */
    List<LibraryIndex> selectUserCreatedLibraries(@Param("userId") String userId);

    /**
     * 更新词库的单词数量
     * @param libraryId 词库ID
     * @param count 单词数量
     * @return 更新结果
     */
    int updateWordCount(@Param("libraryId") Long libraryId, @Param("count") Integer count);

    /**
     * 增加词库的热门程度计数
     * @param libraryId 词库ID
     * @return 更新结果
     */
    int incrementPopularity(@Param("libraryId") Long libraryId);

    /**
     * 根据词库名和创建者ID查询词库
     * @param libraryName 词库名
     * @param creatorId 创建者ID
     * @return 词库信息
     */
    LibraryIndex selectByLibraryNameAndCreator(@Param("libraryName") String libraryName, @Param("creatorId") String creatorId);
    
    /**
     * 获取词库详情，包括词库基本信息、创建者信息和统计信息
     * @param libraryId 词库ID
     * @return 词库详情信息
     */
    Map<String, Object> getLibraryDetail(@Param("libraryId") Long libraryId);
}