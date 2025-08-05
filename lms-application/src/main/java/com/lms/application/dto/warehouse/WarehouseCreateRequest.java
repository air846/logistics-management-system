package com.lms.application.dto.warehouse;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 仓库创建请求DTO
 */
@Data
public class WarehouseCreateRequest {
    
    /**
     * 仓库编码
     */
    @NotBlank(message = "仓库编码不能为空")
    private String code;
    
    /**
     * 仓库名称
     */
    @NotBlank(message = "仓库名称不能为空")
    private String name;
    
    /**
     * 仓库类型
     */
    @NotNull(message = "仓库类型不能为空")
    private Integer type;
    
    /**
     * 仓库地址
     */
    @NotBlank(message = "仓库地址不能为空")
    private String address;
    
    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 管理员ID
     */
    private Long managerId;
    
    /**
     * 仓库容量(立方米)
     */
    @DecimalMin(value = "0.01", message = "仓库容量必须大于0")
    private BigDecimal capacity;
    
    /**
     * 经度
     */
    private BigDecimal longitude;
    
    /**
     * 纬度
     */
    private BigDecimal latitude;
    
    /**
     * 描述
     */
    private String description;
}
