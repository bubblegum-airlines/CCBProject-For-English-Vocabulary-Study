package com.wordlearning.WordCCB.util;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 数据库初始化器
 * 用于初始化数据库结构和基础数据
 */
@Component
public class DbInitializer implements ApplicationRunner {
    

    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 初始化数据库结构
        initializeDatabase();
        // 初始化基础数据
        initializeData();
    }
    
    /**
     * 初始化数据库结构
     */
    private void initializeDatabase() {
        // 这里可以执行创建表的SQL语句
        // 如果使用了MyBatis-Plus的自动建表功能，这里可以省略
    }
    
    /**
     * 初始化基础数据
     */
    private void initializeData() {
        // 初始化一些基础数据
    }
}