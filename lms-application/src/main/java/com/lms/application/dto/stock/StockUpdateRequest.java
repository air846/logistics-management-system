package com.lms.application.dto.stock;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存更新请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StockUpdateRequest extends StockCreateRequest {
    
    /**
     * 库存ID
     */
    @NotNull(message = "库存ID不能为空")
    private Long id;
    
    /**
     * 库存状态
     */
    private Integer status;
    
    /**
     * 版本号（乐观锁）
     */
    @NotNull(message = "版本号不能为空")
    private Long version;
}
