package com.lms.application.dto.warehouse;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 仓库更新请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WarehouseUpdateRequest extends WarehouseCreateRequest {
    
    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long id;
    
    /**
     * 仓库状态
     */
    private Integer status;
    
    /**
     * 版本号（乐观锁）
     */
    @NotNull(message = "版本号不能为空")
    private Long version;
}
