package com.lms.controller;

import com.lms.application.dto.stock.*;
import com.lms.application.service.StockService;
import com.lms.common.response.ApiResponse;
import com.lms.common.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 库存管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
@Tag(name = "库存管理", description = "库存管理相关接口")
public class StockController {
    
    private final StockService stockService;
    
    /**
     * 分页查询库存
     */
    @PostMapping("/query")
    @Operation(summary = "分页查询库存", description = "根据条件分页查询库存列表")
    public ApiResponse<PageResponse<StockResponse>> queryStocks(@RequestBody StockQueryRequest request) {
        log.info("分页查询库存: {}", request);
        PageResponse<StockResponse> result = stockService.queryStocks(request);
        return ApiResponse.success("查询成功", result);
    }
    
    /**
     * 根据ID查询库存
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询库存", description = "根据库存ID查询库存详情")
    public ApiResponse<StockResponse> getStockById(@PathVariable("id") Long id) {
        log.info("查询库存详情: {}", id);
        StockResponse result = stockService.getStockById(id);
        return ApiResponse.success("查询成功", result);
    }
    
    /**
     * 创建库存
     */
    @PostMapping
    @Operation(summary = "创建库存", description = "创建新的库存记录")
    public ApiResponse<StockResponse> createStock(@Valid @RequestBody StockCreateRequest request) {
        log.info("创建库存: {}", request);
        StockResponse result = stockService.createStock(request);
        return ApiResponse.success("创建成功", result);
    }
    
    /**
     * 更新库存
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新库存", description = "更新库存信息")
    public ApiResponse<StockResponse> updateStock(@PathVariable("id") Long id, @Valid @RequestBody StockUpdateRequest request) {
        log.info("更新库存: {} - {}", id, request);
        request.setId(id);
        StockResponse result = stockService.updateStock(request);
        return ApiResponse.success("更新成功", result);
    }
    
    /**
     * 删除库存
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除库存", description = "删除指定库存记录")
    public ApiResponse<Void> deleteStock(@PathVariable("id") Long id) {
        log.info("删除库存: {}", id);
        stockService.deleteStock(id);
        return ApiResponse.success("删除成功");
    }
}
