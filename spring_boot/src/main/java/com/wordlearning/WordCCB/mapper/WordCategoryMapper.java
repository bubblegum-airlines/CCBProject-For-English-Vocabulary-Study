package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.WordCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 词库Mapper接口
 */
@Mapper
public interface WordCategoryMapper extends BaseMapper<WordCategory> {

    /**
     * 更新所有词库的单词数量
     * 调用存储过程update_category_word_count
     */
    void updateCategoryWordCount();
}
