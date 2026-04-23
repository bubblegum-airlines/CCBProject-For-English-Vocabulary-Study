package com.wordlearning.WordCCB.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wordlearning.WordCCB.entity.WordCategory;

import java.util.List;

/**
 * 词库服务接口
 */
public interface WordCategoryService extends IService<WordCategory> {



    /**
     * 更新所有词库的单词数量
     */
    void updateAllCategoryWordCount();

    /**
     * 根据词库名称获取词库信息
     * @param categoryName 词库名称
     * @return 词库信息
     */
    WordCategory getCategoryByName(String categoryName);
}
