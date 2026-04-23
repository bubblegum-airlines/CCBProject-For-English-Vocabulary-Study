package com.wordlearning.WordCCB.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wordlearning.WordCCB.entity.WordCategory;
import com.wordlearning.WordCCB.mapper.WordCategoryMapper;
import com.wordlearning.WordCCB.service.WordCategoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 词库服务实现类
 */
@Service
public class WordCategoryServiceImpl extends ServiceImpl<WordCategoryMapper, WordCategory> implements WordCategoryService {



    /**
     * 更新所有词库的单词数量
     * 修改为不依赖存储过程的实现
     */
    @Override
    public void updateAllCategoryWordCount() {
        // 这里暂时不实现具体逻辑，避免调用不存在的存储过程
        // 在实际应用中，可以通过WordMapper查询每个词库的单词数量并更新
    }

    /**
     * 根据词库名称获取词库信息
     * @param categoryName 词库名称
     * @return 词库信息
     */
    @Override
    public WordCategory getCategoryByName(String categoryName) {
        QueryWrapper<WordCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_name", categoryName);
        return this.getOne(queryWrapper);
    }
}
