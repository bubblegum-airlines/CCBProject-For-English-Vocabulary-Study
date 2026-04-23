package com.wordlearning.WordCCB.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Date;
import java.util.TimeZone;

/**
 * MyBatis-Plus配置类
 */
@Configuration
public class MyBatisPlusConfig implements MetaObjectHandler {

    // 确保应用使用UTC时区
    static {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /**
     * 分页插件配置
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }

    /**
     * 实现MetaObjectHandler接口，自动填充时间字段
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 使用UTC时间填充createTime和updateTime字段
        Date now = new Date();
        this.strictInsertFill(metaObject, "createTime", Date.class, now);
        this.strictInsertFill(metaObject, "updateTime", Date.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 使用UTC时间填充updateTime字段
        this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
    }
}
