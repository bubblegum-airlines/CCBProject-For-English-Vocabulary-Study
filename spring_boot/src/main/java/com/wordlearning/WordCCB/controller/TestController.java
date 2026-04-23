package com.wordlearning.WordCCB.controller;

import com.wordlearning.WordCCB.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于验证API是否正常工作
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    /**
     * 简单的测试接口，返回测试数据
     */
    @GetMapping("/data")
    public Result<Map<String, Object>> getTestData() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "Hello World");
        data.put("status", "success");
        data.put("value", 123);
        return Result.success(data);
    }
}