package com.lms.controller;

import com.lms.application.dto.order.*;
import com.lms.application.service.OrderService;
import com.lms.common.response.ApiResponse;
import com.lms.common.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单相关接口")
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * 分页查询订单
     */
    @GetMapping
    @Operation(summary = "分页查询订单", description = "根据条件分页查询订单列表")
    @PreAuthorize("hasAuthority('order:view')")
    public ApiResponse<PageResponse<OrderResponse>> queryOrders(OrderQueryRequest request) {
        log.info("分页查询订单: {}", request);
        PageResponse<OrderResponse> result = orderService.queryOrders(request);
        return ApiResponse.success("查询成功", result);
    }
    
    /**
     * 根据ID查询订单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询订单详情", description = "根据ID查询订单详细信息")
    @PreAuthorize("hasAuthority('order:view')")
    public ApiResponse<OrderResponse> getOrderById(@PathVariable("id") Long id) {
        log.info("查询订单详情: {}", id);
        OrderResponse result = orderService.getOrderById(id);
        return ApiResponse.success("查询成功", result);
    }
    
    /**
     * 创建订单
     */
    @PostMapping
    @Operation(summary = "创建订单", description = "创建新的订单")
    @PreAuthorize("hasAuthority('order:create')")
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        log.info("创建订单: {}", request);
        OrderResponse result = orderService.createOrder(request);
        return ApiResponse.success("创建成功", result);
    }
    
    /**
     * 更新订单
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新订单", description = "更新订单信息")
    @PreAuthorize("hasAuthority('order:update')")
    public ApiResponse<OrderResponse> updateOrder(@PathVariable("id") Long id, @Valid @RequestBody OrderUpdateRequest request) {
        log.info("更新订单: {} -> {}", id, request);
        request.setId(id);
        OrderResponse result = orderService.updateOrder(request);
        return ApiResponse.success("更新成功", result);
    }
    
    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单", description = "逻辑删除订单")
    @PreAuthorize("hasAuthority('order:delete')")
    public ApiResponse<Void> deleteOrder(@PathVariable("id") Long id) {
        log.info("删除订单: {}", id);
        orderService.deleteOrder(id);
        return ApiResponse.success("删除成功");
    }
    
    /**
     * 更新订单状态
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "更新订单状态", description = "更新订单状态")
    @PreAuthorize("hasAuthority('order:update')")
    public ApiResponse<Void> updateOrderStatus(@PathVariable("id") Long id, @RequestParam Integer status) {
        log.info("更新订单状态: {} -> {}", id, status);
        orderService.updateOrderStatus(id, status);
        return ApiResponse.success("状态更新成功");
    }
}
