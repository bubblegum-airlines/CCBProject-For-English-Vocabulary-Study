package com.ccb.word.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传工具类
 * 提供文件保存、文件类型验证等功能
 */
public class FileUploadUtils {

    // 允许上传的图片类型
    private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};

    /**
     * 保存头像文件
     * @param file 上传的文件
     * @param uploadDir 上传目录
     * @return 保存后的文件名
     * @throws IOException 文件保存异常
     */
    public static String saveAvatarFile(MultipartFile file, String uploadDir) throws IOException {
        // 验证文件类型
        if (!isValidImageType(file.getContentType())) {
            throw new IOException("不支持的文件类型，请上传JPG、PNG、GIF或WebP格式的图片");
        }

        // 验证文件大小（限制为2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new IOException("文件大小不能超过2MB");
        }

        // 确保上传目录存在
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成唯一文件名
        String fileName = generateUniqueFileName(file.getOriginalFilename());
        String filePath = uploadDir + File.separator + fileName;

        // 保存文件
        file.transferTo(new File(filePath));

        return fileName;
    }

    /**
     * 生成唯一文件名
     * @param originalFileName 原始文件名
     * @return 唯一文件名
     */
    private static String generateUniqueFileName(String originalFileName) {
        // 获取文件扩展名
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        // 生成文件名：时间戳 + UUID + 扩展名
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replaceAll("-|", "");
        
        return timestamp + "_" + uuid + extension;
    }

    /**
     * 验证是否为有效的图片类型
     * @param contentType 文件MIME类型
     * @return 是否为有效图片类型
     */
    private static boolean isValidImageType(String contentType) {
        if (contentType == null) {
            return false;
        }
        
        for (String type : ALLOWED_IMAGE_TYPES) {
            if (type.equalsIgnoreCase(contentType)) {
                return true;
            }
        }
        
        return false;
    }
}
