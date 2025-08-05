package com.lms.application.dto.warehouse;

import lombok.Data;

/**
 * 仓库查询请求DTO
 */
@Data
public class WarehouseQueryRequest {
    
    /**
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 每页大小
     */
    private Integer size = 10;
    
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
     * 仓库状态
     */
    private Integer status;
    
    /**
     * 管理员ID
     */
    private Long managerId;
    
    /**
     * 地址关键字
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
     * 最小容量
     */
    private String minCapacity;
    
    /**
     * 最大容量
     */
    private String maxCapacity;
    
    /**
     * 最小使用率
     */
    private String minUsageRate;
    
    /**
     * 最大使用率
     */
    private String maxUsageRate;
    
    /**
     * 排序字段
     */
    private String sortField = "createdAt";
    
    /**
     * 排序方向
     */
    private String sortDirection = "desc";
}
