package com.lms.application.dto.vehicle;

import lombok.Data;

/**
 * 车辆查询请求DTO
 */
@Data
public class VehicleQueryRequest {
    
    /**
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 每页大小
     */
    private Integer size = 10;
    
    /**
     * 车辆编号
     */
    private String vehicleNo;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 车辆类型
     */
    private Integer vehicleType;
    
    /**
     * 车辆品牌
     */
    private String brand;
    
    /**
     * 车辆型号
     */
    private String model;
    
    /**
     * 驾驶员ID
     */
    private Long driverId;
    
    /**
     * 驾驶员姓名
     */
    private String driverName;
    
    /**
     * 车辆状态
     */
    private Integer status;
    
    /**
     * 燃油类型
     */
    private Integer fuelType;
    
    /**
     * 是否即将年检到期
     */
    private Boolean inspectionExpiringSoon;
    
    /**
     * 是否即将保险到期
     */
    private Boolean insuranceExpiringSoon;
    
    /**
     * 是否年检已过期
     */
    private Boolean inspectionExpired;
    
    /**
     * 是否保险已过期
     */
    private Boolean insuranceExpired;
    
    /**
     * 排序字段
     */
    private String sortField = "createdAt";
    
    /**
     * 排序方向
     */
    private String sortDirection = "desc";
}
