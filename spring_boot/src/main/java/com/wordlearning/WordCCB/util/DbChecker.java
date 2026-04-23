package com.wordlearning.WordCCB.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 数据库检查器
 * 用于检查数据库连接和表结构
 */
@Component
public class DbChecker implements CommandLineRunner {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public void run(String... args) throws Exception {
        try {
            // 检查数据库连接
            String version = jdbcTemplate.queryForObject("SELECT VERSION()", String.class);
            System.out.println("数据库连接成功，版本: " + version);
            
            // 检查是否存在stardict表
            boolean tableExists = checkTableExists("stardict");
            System.out.println("stardict表存在: " + tableExists);
            
        } catch (Exception e) {
            System.err.println("数据库检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查表是否存在
     */
    private boolean checkTableExists(String tableName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, new Object[]{tableName}, (rs, rowNum) -> rs.getInt(1));
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
}