package com.lms.controller;

import com.lms.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 */
@Slf4j
@RestController
@RequestMapping("/health")
@Tag(name = "健康检查", description = "系统健康检查接口")
public class HealthController {
    
    /**
     * 系统健康检查
     */
    @GetMapping
    @Operation(summary = "系统健康检查", description = "检查系统是否正常运行")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("application", "Logistics Management System");
        healthInfo.put("version", "1.0.0-SNAPSHOT");
        
        return ApiResponse.success("系统运行正常", healthInfo);
    }
    
    /**
     * 系统信息
     */
    @GetMapping("/info")
    @Operation(summary = "系统信息", description = "获取系统基本信息")
    public ApiResponse<Map<String, Object>> info() {
        Map<String, Object> systemInfo = new HashMap<>();
        systemInfo.put("application", "Logistics Management System");
        systemInfo.put("version", "1.0.0-SNAPSHOT");
        systemInfo.put("description", "物流管理系统");
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        systemInfo.put("osName", System.getProperty("os.name"));
        systemInfo.put("osVersion", System.getProperty("os.version"));
        systemInfo.put("timestamp", LocalDateTime.now());
        
        return ApiResponse.success("获取成功", systemInfo);
    }
}
