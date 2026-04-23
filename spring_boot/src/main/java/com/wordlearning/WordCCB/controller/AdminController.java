package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.entity.Admin;
import com.wordlearning.WordCCB.entity.User;
import com.wordlearning.WordCCB.entity.LibraryIndex;
import com.wordlearning.WordCCB.entity.LearningNote;
import com.wordlearning.WordCCB.dto.ActivityLogDTO;
import com.wordlearning.WordCCB.service.AdminService;
import com.wordlearning.WordCCB.service.UserService;
import com.wordlearning.WordCCB.service.LibraryIndexService;
import com.wordlearning.WordCCB.service.LibraryCommentService;
import com.wordlearning.WordCCB.service.MemoryRecordService;
import com.wordlearning.WordCCB.service.LearningNoteService;
import com.wordlearning.WordCCB.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private LibraryIndexService libraryIndexService;
    
    @Autowired
    private LibraryCommentService libraryCommentService;
    
    @Autowired
    private MemoryRecordService memoryRecordService;
    
    @Autowired
    private LearningNoteService learningNoteService;
    
    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params, 
                                     @RequestHeader(value = "X-Forwarded-For", defaultValue = "127.0.0.1") String ip) {
        try {
            // 获取用户名和密码
            String username = params.get("username");
            String password = params.get("password");
            
            // 验证参数
            if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
                return createErrorResponse("用户名或密码不能为空");
            }
            
            // 调用登录服务
            Admin admin = adminService.login(username, password, ip);
            
            // 检查登录结果
            if (admin == null) {
                return createErrorResponse("用户名或密码错误");
            }
            
            // 生成JWT令牌
            String token = jwtUtil.generateAdminToken(admin.getAdmin_name(), String.valueOf(admin.getAdmin_id()));
            
            // 构建成功响应
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "登录成功");
            result.put("token", token);
            
            // 构建安全的管理员信息，不返回敏感字段
            Map<String, Object> adminInfo = new HashMap<>();
            adminInfo.put("admin_id", admin.getAdmin_id());
            adminInfo.put("admin_name", admin.getAdmin_name());
            adminInfo.put("nickname", admin.getNickname());
            adminInfo.put("email", admin.getEmail());
            
            result.put("admin", adminInfo);
            
            return result;
        } catch (Exception e) {
            // 记录异常日志
            e.printStackTrace();
            return createErrorResponse("登录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取管理员信息
     */
    @GetMapping("/info")
    public Map<String, Object> getAdminInfo(@RequestHeader("Authorization") String token) {
        try {
            // 解析JWT令牌获取管理员ID
            String tokenValue = token.replace("Bearer ", "");
            String userIdStr = jwtUtil.getUserIdFromToken(tokenValue, "admin");
            
            if (userIdStr == null) {
                return createErrorResponse("无效的令牌");
            }
            
            String adminId = userIdStr;
            
            // 查询管理员信息
            Admin admin = adminService.getAdminById(adminId);
            
            if (admin == null) {
                return createErrorResponse("管理员不存在");
            }
            
            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            
            // 构建管理员信息的字段映射，确保与Admin实体类字段名一致
            Map<String, Object> adminInfo = new HashMap<>();
            adminInfo.put("admin_id", admin.getAdmin_id());
            adminInfo.put("admin_name", admin.getAdmin_name());
            adminInfo.put("nickname", admin.getNickname());
            adminInfo.put("email", admin.getEmail());
            adminInfo.put("status", admin.getStatus());
            adminInfo.put("create_time", admin.getCreateTime());
            adminInfo.put("update_time", admin.getUpdateTime());
            adminInfo.put("last_login_ip", admin.getLastLoginIp());
            adminInfo.put("last_login_time", admin.getLastLoginTime());
            
            result.put("admin", adminInfo);
            
            return result;
        } catch (Exception e) {
            // 记录异常日志
            e.printStackTrace();
            return createErrorResponse("获取管理员信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/dashboard/stats")
    public Map<String, Object> getDashboardStats() {
        try {
            // 获取所有用户数量（不包含管理员）
            long totalUsers = userService.count();
            
            // 获取总词库数
            long totalLibraries = libraryIndexService.count();
            
            // 获取总评论数
            long totalComments = libraryCommentService.count();
            
            // 获取所有用户学习的单词总量
            int totalLearnedWords = memoryRecordService.getAllLearnedWordCount();
            
            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取统计数据成功");
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", totalUsers);
            stats.put("totalLibraries", totalLibraries);
            stats.put("totalComments", totalComments);
            stats.put("totalLearnedWords", totalLearnedWords);
            
            result.put("data", stats);
            
            return result;
        } catch (Exception e) {
            // 记录异常日志
            e.printStackTrace();
            return createErrorResponse("获取统计数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取系统活动日志
     */
    @GetMapping("/dashboard/logs")
    public Map<String, Object> getActivityLogs() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<ActivityLogDTO> allLogs = new ArrayList<>();
            
            // 获取用户注册日志
            List<User> users = userService.list();
            for (User user : users) {
                if (user.getRegisterTime() != null) {
                    ActivityLogDTO log = new ActivityLogDTO();
                    log.setTime(sdf.format(user.getRegisterTime()));
                    log.setUser(user.getUsername());
                    log.setAction("注册了新账号");
                    log.setStatus("成功");
                    allLogs.add(log);
                }
            }
            
            // 获取新建词库日志
            List<LibraryIndex> libraries = libraryIndexService.list();
            for (LibraryIndex library : libraries) {
                if (library.getCreateTime() != null) {
                    ActivityLogDTO log = new ActivityLogDTO();
                    log.setTime(sdf.format(library.getCreateTime()));
                    // 查询创建者用户名
                    User creator = userService.getById(String.valueOf(library.getCreatorId()));
                    log.setUser(creator != null ? creator.getUsername() : "用户" + library.getCreatorId());
                    log.setAction("创建了新的词库 \"" + library.getLibraryName() + "\"");
                    log.setStatus("成功");
                    allLogs.add(log);
                }
            }
            
            // 获取笔记日志
            List<LearningNote> notes = learningNoteService.list();
            for (LearningNote note : notes) {
                if (note.getCreateTime() != null) {
                    ActivityLogDTO log = new ActivityLogDTO();
                    log.setTime(sdf.format(note.getCreateTime()));
                    // 查询创建者用户名
                    User creator = userService.getById(String.valueOf(note.getUserId()));
                    log.setUser(creator != null ? creator.getUsername() : "用户" + note.getUserId());
                    log.setAction("创建了新的笔记");
                    log.setStatus("成功");
                    allLogs.add(log);
                }
            }
            
            // 按时间倒序排序
            allLogs.sort((a, b) -> {
                try {
                    return sdf.parse(b.getTime()).compareTo(sdf.parse(a.getTime()));
                } catch (Exception e) {
                    return 0;
                }
            });
            
            // 只返回最新的10条记录
            List<ActivityLogDTO> recentLogs = allLogs.stream()
                .limit(10)
                .collect(Collectors.toList());
            
            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取活动日志成功");
            result.put("data", recentLogs);
            
            return result;
        } catch (Exception e) {
            // 记录异常日志
            e.printStackTrace();
            return createErrorResponse("获取活动日志失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", 401);
        errorResponse.put("message", message);
        return errorResponse;
    }
}
