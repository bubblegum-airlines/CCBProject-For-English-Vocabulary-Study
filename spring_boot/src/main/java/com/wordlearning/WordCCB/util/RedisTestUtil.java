package com.wordlearning.WordCCB.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Redis测试工具类，用于验证Redis连接是否正常
 */
@Component
public class RedisTestUtil {

    private static final Logger log = LoggerFactory.getLogger(RedisTestUtil.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 初始化时测试Redis连接
     */
    @PostConstruct
    public void testRedisConnection() {
        try {
            // 测试Redis连接
            String key = "test:connection";
            String value = "Redis connection test successful!";
            
            // 设置值
            redisTemplate.opsForValue().set(key, value);
            log.info("Redis set key: {}, value: {}", key, value);
            
            // 获取值
            String result = (String) redisTemplate.opsForValue().get(key);
            log.info("Redis get key: {}, value: {}", key, result);
            
            // 删除值
            Boolean deleted = redisTemplate.delete(key);
            log.info("Redis delete key: {}, result: {}", key, deleted);
            
            if (value.equals(result)) {
                log.info("Redis connection test passed!");
            } else {
                log.error("Redis connection test failed!");
            }
        } catch (Exception e) {
            log.error("Redis connection test error: {}", e.getMessage(), e);
        }
    }
}