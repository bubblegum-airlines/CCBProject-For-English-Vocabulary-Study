package com.wordlearning.WordCCB.dto;

import lombok.Data;

/**
 * 系统活动日志DTO
 */
@Data
public class ActivityLogDTO {
    
    private String time;      // 时间
    private String user;       // 用户
    private String action;     // 操作
    private String status;     // 状态
}
