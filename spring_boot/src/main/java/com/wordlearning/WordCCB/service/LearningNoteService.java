package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.common.PageResult;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LearningNote;
import com.wordlearning.WordCCB.entity.NoteLike;
import java.util.List;

/**
 * 学习笔记服务接口
 * 定义学习笔记相关的业务逻辑
 */
public interface LearningNoteService extends IService<LearningNote> {

    /**
     * 添加学习笔记
     * @param note 学习笔记对象
     * @return 操作结果
     */
    Result<?> addNote(LearningNote note);

    /**
     * 根据词库ID获取学习笔记列表（分页）
     * @param libraryId 词库ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param currentUserId 当前用户ID（用于判断是否点赞）
     * @return 分页结果
     */
    Result<PageResult<LearningNote>> getNotesByLibraryId(Long libraryId, Integer pageNum, Integer pageSize, String currentUserId);

    /**
     * 获取词库热门学习笔记
     * @param libraryId 词库ID
     * @param limit 获取数量
     * @return 热门笔记列表
     */
    Result<List<LearningNote>> getHotNotes(Long libraryId, Integer limit);

    /**
     * 点赞学习笔记
     * @param noteId 笔记ID
     * @param userId 用户ID
     * @return 操作结果
     */
    Result<?> likeNote(Long noteId, String userId);

    /**
     * 取消点赞学习笔记
     * @param noteId 笔记ID
     * @param userId 用户ID
     * @return 操作结果
     */
    Result<?> unlikeNote(Long noteId, String userId);

    /**
     * 更新学习笔记
     * @param note 学习笔记对象
     * @return 操作结果
     */
    Result<?> updateNote(LearningNote note);

    /**
     * 删除学习笔记
     * @param noteId 笔记ID
     * @param userId 用户ID（用于验证权限）
     * @return 操作结果
     */
    Result<?> deleteNote(Long noteId, String userId);

    /**
     * 获取学习笔记详情
     * @param noteId 笔记ID
     * @param currentUserId 当前用户ID（用于判断是否点赞）
     * @return 笔记详情
     */
    Result<LearningNote> getNoteDetail(Long noteId, String currentUserId);

    /**
     * 根据用户ID获取学习笔记列表
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Result<PageResult<LearningNote>> getNotesByUserId(String userId, Integer pageNum, Integer pageSize);
}
