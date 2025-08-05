package com.lms.controller;

import com.lms.application.dto.warehouse.*;
import com.lms.application.service.WarehouseService;
import com.lms.common.response.ApiResponse;
import com.lms.common.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仓库管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/warehouses")
@RequiredArgsConstructor
@Tag(name = "仓库管理", description = "仓库管理相关接口")
public class WarehouseController {
    
    private final WarehouseService warehouseService;
    
    /**
     * 分页查询仓库
     */
    @PostMapping("/query")
    @Operation(summary = "分页查询仓库", description = "根据条件分页查询仓库列表")
    public ApiResponse<PageResponse<WarehouseResponse>> queryWarehouses(@RequestBody WarehouseQueryRequest request) {
        log.info("分页查询仓库: {}", request);
        PageResponse<WarehouseResponse> result = warehouseService.queryWarehouses(request);
        return ApiResponse.success("查询成功", result);
    }
    
    /**
     * 根据ID查询仓库
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询仓库", description = "根据仓库ID查询仓库详情")
    public ApiResponse<WarehouseResponse> getWarehouseById(@PathVariable("id") Long id) {
        log.info("查询仓库详情: {}", id);
        WarehouseResponse result = warehouseService.getWarehouseById(id);
        return ApiResponse.success("查询成功", result);
    }
    
    /**
     * 创建仓库
     */
    @PostMapping
    @Operation(summary = "创建仓库", description = "创建新的仓库")
    public ApiResponse<WarehouseResponse> createWarehouse(@Valid @RequestBody WarehouseCreateRequest request) {
        log.info("创建仓库: {}", request);
        WarehouseResponse result = warehouseService.createWarehouse(request);
        return ApiResponse.success("创建成功", result);
    }
    
    /**
     * 更新仓库
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新仓库", description = "更新仓库信息")
    public ApiResponse<WarehouseResponse> updateWarehouse(@PathVariable("id") Long id, @Valid @RequestBody WarehouseUpdateRequest request) {
        log.info("更新仓库: {} - {}", id, request);
        request.setId(id);
        WarehouseResponse result = warehouseService.updateWarehouse(request);
        return ApiResponse.success("更新成功", result);
    }
    
    /**
     * 删除仓库
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除仓库", description = "删除指定仓库")
    public ApiResponse<Void> deleteWarehouse(@PathVariable("id") Long id) {
        log.info("删除仓库: {}", id);
        warehouseService.deleteWarehouse(id);
        return ApiResponse.success("删除成功");
    }
    
    /**
     * 更新仓库状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新仓库状态", description = "更新仓库状态")
    public ApiResponse<Void> updateWarehouseStatus(@PathVariable("id") Long id, @RequestParam Integer status) {
        log.info("更新仓库状态: {} -> {}", id, status);
        warehouseService.updateWarehouseStatus(id, status);
        return ApiResponse.success("状态更新成功");
    }
    
    /**
     * 获取所有启用的仓库
     */
    @GetMapping("/active")
    @Operation(summary = "获取所有启用的仓库", description = "获取所有状态为启用的仓库列表")
    public ApiResponse<List<WarehouseResponse>> getAllActiveWarehouses() {
        log.info("获取所有启用的仓库");
        List<WarehouseResponse> result = warehouseService.getAllActiveWarehouses();
        return ApiResponse.success("查询成功", result);
    }
}
