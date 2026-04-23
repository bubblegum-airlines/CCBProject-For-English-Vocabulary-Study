package com.wordlearning.WordCCB.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 词库索引表实体类
 * 管理词库信息，包括官方词库和用户自制词库
 */
@Data
public class LibraryIndex {
    
    @TableId(type = IdType.AUTO)
    private Long libraryId;  // 词库ID（唯一标识，区分同名词库）
    
    private String creatorId;  // 创建人ID
    
    private String libraryName;  // 词库名
    
    private Integer totalWords;  // 词库名词汇总数（自动统计词库表中该词库的单词数量）
    
    private Integer isPublic;  // 是否公开（1=公开，可被其他用户选择；0=私有，仅创建者可见）
    
    private Integer popularity;  // 热门程度（统计被其他用户选择的次数）
    
    private Date createTime;  // 创建时间
    
    private String description;  // 词库描述（用户上传时填写，如 "考研高频词整理"）
}