package com.lms.application.dto.warehouse;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 仓库响应DTO
 */
@Data
@Builder
public class WarehouseResponse {
    
    /**
     * 仓库ID
     */
    private Long id;
    
    /**
     * 仓库编码
     */
    private String code;
    
    /**
     * 仓库名称
     */
    private String name;
    
    /**
     * 仓库类型
     */
    private Integer type;
    
    /**
     * 仓库类型名称
     */
    private String typeName;
    
    /**
     * 仓库地址
     */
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
     * 管理员姓名
     */
    private String managerName;
    

    
    /**
     * 仓库容量(立方米)
     */
    private BigDecimal capacity;
    
    /**
     * 已用容量(立方米)
     */
    private BigDecimal usedCapacity;
    
    /**
     * 剩余容量(立方米)
     */
    private BigDecimal remainingCapacity;
    
    /**
     * 使用率(%)
     */
    private BigDecimal usageRate;
    
    /**
     * 经度
     */
    private BigDecimal longitude;
    
    /**
     * 纬度
     */
    private BigDecimal latitude;
    
    /**
     * 仓库状态
     */
    private Integer status;
    
    /**
     * 仓库状态名称
     */
    private String statusName;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 版本号
     */
    private Long version;
}
