package com.lms.controller;

import com.lms.common.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 车辆管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    /**
     * 分页查询车辆
     */
    @PostMapping("/query")
    public ApiResponse<String> queryVehicles(@RequestBody Object request) {
        try {
            log.info("收到车辆查询请求: {}", request);
            return ApiResponse.success("车辆查询功能正在开发中");
        } catch (Exception e) {
            log.error("查询车辆失败", e);
            return ApiResponse.error("查询车辆失败: " + e.getMessage());
        }
    }

    /**
     * 测试方法
     */
    @GetMapping("/test")
    public ApiResponse<String> test() {
        return ApiResponse.success("VehicleController is working!");
    }
}
