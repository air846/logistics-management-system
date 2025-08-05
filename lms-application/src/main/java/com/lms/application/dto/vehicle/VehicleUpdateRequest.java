package com.lms.application.dto.vehicle;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 车辆更新请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleUpdateRequest extends VehicleCreateRequest {
    
    /**
     * 车辆ID
     */
    @NotNull(message = "车辆ID不能为空")
    private Long id;
    
    /**
     * 车辆状态
     */
    private Integer status;
    
    /**
     * 版本号（乐观锁）
     */
    @NotNull(message = "版本号不能为空")
    private Long version;
}
