package com.lms.controller;

import com.lms.application.dto.dashboard.DashboardStatsResponse;
import com.lms.application.service.DashboardService;
import com.lms.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘控制器
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "仪表盘", description = "仪表盘统计数据接口")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    @Operation(summary = "获取仪表盘统计数据", description = "获取订单、收入等统计数据")
    public ApiResponse<DashboardStatsResponse> getDashboardStats() {
        log.info("获取仪表盘统计数据");
        DashboardStatsResponse stats = dashboardService.getDashboardStats();
        return ApiResponse.success("获取成功", stats);
    }
}
