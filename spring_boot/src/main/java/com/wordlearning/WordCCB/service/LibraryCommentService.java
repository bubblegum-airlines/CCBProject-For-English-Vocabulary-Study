package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.common.Result;
import com.wordlearning.WordCCB.entity.LibraryComment;
import java.util.Map;

/**
 * 词库评论服务接口
 * 提供词库评论相关的业务逻辑服务
 */
public interface LibraryCommentService extends IService<LibraryComment> {

    /**
     * 添加评论
     * @param comment 评论信息
     * @return 评论ID
     */
    Result<?> addComment(LibraryComment comment);

    /**
     * 获取词库评论列表
     * @param libraryId 词库ID
     * @param page 页码
     * @param size 每页数量
     * @param currentUserId 当前用户ID
     * @return 评论列表及总数
     */
    Result<?> getCommentsByLibraryId(String libraryId, Integer page, Integer size, String currentUserId);

    /**
     * 点赞评论
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 点赞结果
     */
    Result<?> likeComment(Long commentId, String userId);

    /**
     * 取消点赞
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 取消结果
     */
    Result<?> unlikeComment(Long commentId, String userId);

    /**
     * 获取热门评论
     * @param libraryId 词库ID
     * @param limit 数量限制
     * @return 热门评论列表
     */
    Result<?> getHotComments(String libraryId, Integer limit);

    /**
     * 删除评论
     * @param commentId 评论ID
     * @param userId 用户ID
     * @param tokenType token类型（user或admin）
     * @return 操作结果
     */
    Result<?> deleteComment(Long commentId, String userId, String tokenType);
}
