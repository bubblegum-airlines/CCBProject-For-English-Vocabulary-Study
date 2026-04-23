package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.common.PageResult;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LearningNote;
import com.wordlearning.WordCCB.entity.NoteLike;
import com.wordlearning.WordCCB.mapper.LearningNoteMapper;
import com.wordlearning.WordCCB.mapper.NoteLikeMapper;
import com.wordlearning.WordCCB.service.LearningNoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Date;
import java.util.List;

/**
 * 学习笔记服务实现类
 * 实现学习笔记相关的业务逻辑
 */
@Service
@Transactional
public class LearningNoteServiceImpl extends ServiceImpl<LearningNoteMapper, LearningNote> implements LearningNoteService {

    private static final Logger log = LoggerFactory.getLogger(LearningNoteServiceImpl.class);

    @Autowired
    private LearningNoteMapper learningNoteMapper;

    @Autowired
    private NoteLikeMapper noteLikeMapper;

    @Override
    public Result<?> addNote(LearningNote note) {
        try {
            // 设置创建和更新时间
            note.setCreateTime(new Date());
            note.setUpdateTime(new Date());
            
            // 保存笔记
            boolean result = save(note);
            return result ? Result.success("添加成功") : Result.error("添加失败");
        } catch (Exception e) {
            log.error("添加学习笔记失败", e);
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    @Override
    public Result<PageResult<LearningNote>> getNotesByLibraryId(Long libraryId, Integer pageNum, Integer pageSize, String currentUserId) {
        try {
            // 计算偏移量
            int offset = (pageNum - 1) * pageSize;
            
            // 获取笔记列表
            List<LearningNote> notes = learningNoteMapper.getNotesByLibraryId(libraryId, offset, pageSize);
            
            // 如果当前用户ID不为空，则检查每个笔记是否被当前用户点赞
            if (currentUserId != null) {
                for (LearningNote note : notes) {
                    Integer count = learningNoteMapper.isNoteLikedByUser(note.getNoteId(), currentUserId);
                    note.setIsLiked(count != null && count > 0);
                }
            } else {
                // 如果没有当前用户ID，则默认所有笔记都未被点赞
                for (LearningNote note : notes) {
                    note.setIsLiked(false);
                }
            }
            
            // 获取总数
            Integer total = learningNoteMapper.getNoteCountByLibraryId(libraryId);
            
            // 构建分页结果
            PageResult<LearningNote> result = new PageResult<>();
            result.setList(notes);
            result.setTotal(total);
            result.setPageNum(pageNum);
            result.setPageSize(pageSize);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取词库学习笔记列表失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<LearningNote>> getHotNotes(Long libraryId, Integer limit) {
        try {
            List<LearningNote> notes = learningNoteMapper.getHotNotes(libraryId, limit);
            return Result.success(notes);
        } catch (Exception e) {
            log.error("获取热门笔记失败", e);
            return Result.error("获取热门笔记失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> likeNote(Long noteId, String userId) {
        try {
            // 检查是否已点赞
            Integer count = learningNoteMapper.isNoteLikedByUser(noteId, userId);
            if (count != null && count > 0) {
                return Result.error("已经点赞过了");
            }
            
            // 创建点赞记录
            NoteLike noteLike = new NoteLike();
            noteLike.setNoteId(noteId);
            noteLike.setUserId(userId);
            noteLike.setCreateTime(new Date());
            
            // 保存点赞记录
            boolean saveResult = noteLikeMapper.insert(noteLike) > 0;
            if (saveResult) {
                return Result.success("点赞成功");
            }
            
            return Result.error("点赞失败");
        } catch (Exception e) {
            log.error("点赞笔记失败", e);
            return Result.error("点赞失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> unlikeNote(Long noteId, String userId) {
        try {
            // 删除点赞记录
            LambdaQueryWrapper<NoteLike> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(NoteLike::getNoteId, noteId).eq(NoteLike::getUserId, userId);
            
            int deleteCount = noteLikeMapper.delete(wrapper);
            
            if (deleteCount > 0) {
                return Result.success("取消点赞成功");
            }
            
            return Result.error("取消点赞失败");
        } catch (Exception e) {
            log.error("取消点赞笔记失败", e);
            return Result.error("取消点赞失败：" + e.getMessage());
        }
    }

    @Override
    public Result<?> updateNote(LearningNote note) {
        try {
            // 设置更新时间
            note.setUpdateTime(new Date());
            
            // 验证权限并更新
            LambdaQueryWrapper<LearningNote> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearningNote::getNoteId, note.getNoteId())
                   .eq(LearningNote::getUserId, note.getUserId());
            
            // 创建更新对象
            LearningNote updateNote = new LearningNote();
            updateNote.setContent(note.getContent());
            updateNote.setUpdateTime(note.getUpdateTime());
            
            boolean result = update(updateNote, wrapper);
            return result ? Result.success("更新成功") : Result.error("更新失败，无权限或笔记不存在");
        } catch (Exception e) {
            log.error("更新笔记失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteNote(Long noteId, String userId) {
        try {
            // 验证权限
            LambdaQueryWrapper<LearningNote> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearningNote::getNoteId, noteId);
            
            // 如果userId不为null，则验证用户权限（只能删除自己的笔记）
            // 如果userId为null，则表示是管理员操作，可以删除任意笔记
            if (userId != null) {
                wrapper.eq(LearningNote::getUserId, userId);
            }
            
            // 删除笔记
            boolean noteResult = remove(wrapper);
            
            if (noteResult) {
                // 删除相关的点赞记录
                LambdaQueryWrapper<NoteLike> likeWrapper = new LambdaQueryWrapper<>();
                likeWrapper.eq(NoteLike::getNoteId, noteId);
                noteLikeMapper.delete(likeWrapper);
                
                return Result.success("删除成功");
            }
            
            return Result.error("删除失败，无权限或笔记不存在");
        } catch (Exception e) {
            log.error("删除笔记失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @Override
    public Result<LearningNote> getNoteDetail(Long noteId, String currentUserId) {
        try {
            // 获取笔记
            LearningNote note = getById(noteId);
            
            if (note != null) {
                // 更新笔记的最后查看时间（通过更新update_time字段实现）
                LearningNote updateNote = new LearningNote();
                updateNote.setNoteId(note.getNoteId());
                updateNote.setUpdateTime(new Date());
                updateById(updateNote);
                
                // 检查当前用户是否已点赞
                if (currentUserId != null) {
                    Integer count = learningNoteMapper.isNoteLikedByUser(note.getNoteId(), currentUserId);
                    note.setIsLiked(count != null && count > 0);
                } else {
                    note.setIsLiked(false);
                }
                
                // 设置点赞数
                LambdaQueryWrapper<NoteLike> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(NoteLike::getNoteId, note.getNoteId());
                long count = noteLikeMapper.selectCount(wrapper);
                note.setLikeCount(Math.toIntExact(count));
            } else {
                return Result.error("笔记不存在");
            }
            
            return Result.success(note);
        } catch (Exception e) {
            log.error("获取笔记详情失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }

    @Override
    public Result<PageResult<LearningNote>> getNotesByUserId(String userId, Integer pageNum, Integer pageSize) {
        try {
            // 计算偏移量
            int offset = (pageNum - 1) * pageSize;
            
            // 获取笔记列表
            List<LearningNote> notes = learningNoteMapper.getNotesByUserId(userId, offset, pageSize);
            
            // 获取总数
            LambdaQueryWrapper<LearningNote> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearningNote::getUserId, userId);
            long total = count(wrapper);
            
            // 构建分页结果
            PageResult<LearningNote> result = new PageResult<>();
            result.setList(notes);
            result.setTotal(Math.toIntExact(total));
            result.setPageNum(pageNum);
            result.setPageSize(pageSize);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户发布的笔记失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
}
