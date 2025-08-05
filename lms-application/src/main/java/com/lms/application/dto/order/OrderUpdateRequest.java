package com.lms.application.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单更新请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderUpdateRequest extends OrderCreateRequest {
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long id;
    
    /**
     * 订单状态
     */
    private Integer status;
    
    /**
     * 版本号（乐观锁）
     */
    @NotNull(message = "版本号不能为空")
    private Long version;
}
