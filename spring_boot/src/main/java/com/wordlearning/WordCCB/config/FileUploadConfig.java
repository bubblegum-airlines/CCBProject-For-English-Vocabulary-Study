package com.wordlearning.WordCCB.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 文件上传配置类
 * 用于配置静态资源映射，使上传的头像可以通过HTTP访问
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取当前工作目录
        String basePath = System.getProperty("user.dir");
        
        // 将/upload/**路径映射到本地磁盘的upload目录
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + basePath + "/upload/");
        
        // 将/uploads/avatars/**路径映射到本地磁盘的uploads/avatars目录
        registry.addResourceHandler("/uploads/avatars/**")
                .addResourceLocations("file:" + basePath + "/uploads/avatars/");
    }
}
