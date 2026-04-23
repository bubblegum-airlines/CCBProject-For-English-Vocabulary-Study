package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.CommentLike;
import com.wordlearning.WordCCB.entity.LibraryComment;
import com.wordlearning.WordCCB.mapper.CommentLikeMapper;
import com.wordlearning.WordCCB.mapper.LibraryCommentMapper;
import com.wordlearning.WordCCB.service.LibraryCommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 词库评论服务实现类
 * 实现词库评论相关的业务逻辑
 */
@Service
public class LibraryCommentServiceImpl extends ServiceImpl<LibraryCommentMapper, LibraryComment> implements LibraryCommentService {

    private static final Logger log = LoggerFactory.getLogger(LibraryCommentServiceImpl.class);

    @Autowired
    private LibraryCommentMapper libraryCommentMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Override
    public Result<?> addComment(LibraryComment comment) {
        try {
            // 设置创建时间
            comment.setCreateTime(new Date());
            // 设置点赞数初始值为0
            comment.setLikeCount(0);
            // 保存评论
            save(comment);
            return Result.success(comment.getId());
        } catch (Exception e) {
            log.error("添加评论失败", e);
            return Result.error("评论失败：" + e.getMessage());
        }
    }

    @Override
    public Result<?> getCommentsByLibraryId(String libraryId, Integer page, Integer size, String currentUserId) {
        try {
            log.info("获取词库评论列表, libraryId={}, page={}, size={}, currentUserId={}", libraryId, page, size, currentUserId);
            
            // 调用Mapper获取所有评论
            List<LibraryComment> commentList = libraryCommentMapper.getCommentsByLibraryId(libraryId);
            // 获取评论总数
            Integer total = libraryCommentMapper.getCommentCountByLibraryId(libraryId);
            
            // 计算分页参数
            int offset = (page - 1) * size;
            int end = Math.min(offset + size, commentList.size());
            
            // 执行内存分页
            List<LibraryComment> pagedComments;
            if (offset >= commentList.size()) {
                pagedComments = Collections.emptyList();
            } else {
                pagedComments = commentList.subList(offset, end);
            }
            
            // 检查每个评论是否被当前用户点赞
            if (currentUserId != null) {
                for (LibraryComment comment : pagedComments) {
                    Integer count = commentLikeMapper.existsByCommentIdAndUserIdStr(comment.getId(), currentUserId);
                    comment.setIsLiked(count != null && count > 0);
                }
            } else {
                // 如果没有当前用户ID，则默认所有评论都未被点赞
                for (LibraryComment comment : pagedComments) {
                    comment.setIsLiked(false);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", pagedComments);
            result.put("total", total);
            result.put("pageNum", page);
            result.put("pageSize", size);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取词库评论列表失败", e);
            return Result.error("获取评论列表失败：" + e.getMessage());
        }
    }

    @Transactional
    @Override
    public Result<?> likeComment(Long commentId, String userId) {
        try {
            // 检查是否已经点赞
            Integer exists = commentLikeMapper.existsByCommentIdAndUserIdStr(commentId, userId);
            if (exists > 0) {
                return Result.error("已经点赞过");
            }
            
            // 添加点赞记录
            CommentLike commentLike = new CommentLike();
            commentLike.setCommentId(commentId);
            commentLike.setUserIdStr(userId);
            commentLike.setCreateTime(new Date());
            commentLikeMapper.insert(commentLike);
            
            // 直接更新点赞数，不使用updateById避免update_time问题
            LambdaUpdateWrapper<LibraryComment> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.setSql("likes_count = likes_count + 1");
            updateWrapper.eq(LibraryComment::getId, commentId);
            update(updateWrapper);
            
            return Result.success("点赞成功");
        } catch (Exception e) {
            log.error("点赞失败", e);
            return Result.error("点赞失败：" + e.getMessage());
        }
    }

    @Transactional
    @Override
    public Result<?> unlikeComment(Long commentId, String userId) {
        try {
            // 删除点赞记录
            int result = commentLikeMapper.deleteByCommentIdAndUserIdStr(commentId, userId);
            if (result > 0) {
                // 直接更新点赞数，使用SQL避免update_time问题
                LambdaUpdateWrapper<LibraryComment> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.setSql("likes_count = GREATEST(likes_count - 1, 0)");
                updateWrapper.eq(LibraryComment::getId, commentId);
                update(updateWrapper);
                return Result.success("取消点赞成功");
            }
            return Result.error("取消点赞失败，未找到点赞记录");
        } catch (Exception e) {
            log.error("取消点赞失败", e);
            return Result.error("取消点赞失败：" + e.getMessage());
        }
    }

    @Override
    public Result<?> getHotComments(String libraryId, Integer limit) {
        try {
            List<LibraryComment> hotComments = libraryCommentMapper.getHotComments(libraryId, limit);
            return Result.success(hotComments);
        } catch (Exception e) {
            log.error("获取热门评论失败", e);
            return Result.error("获取热门评论失败：" + e.getMessage());
        }
    }

    @Override
    public Result<?> deleteComment(Long commentId, String userId, String tokenType) {
        try {
            LibraryComment comment = getById(commentId);
            // 如果是管理员或者是评论创建者，则允许删除
            if (comment != null && ("admin".equals(tokenType) || comment.getUserId().equals(userId))) {
                boolean result = removeById(commentId);
                if (result) {
                    // 删除相关的点赞记录
                    commentLikeMapper.deleteByCommentId(commentId);
                    return Result.success("删除成功");
                } else {
                    return Result.error("删除失败");
                }
            }
            return Result.error("删除失败，无权限或评论不存在");
        } catch (Exception e) {
            log.error("删除评论失败", e);
            return Result.error("删除评论失败：" + e.getMessage());
        }
    }
}