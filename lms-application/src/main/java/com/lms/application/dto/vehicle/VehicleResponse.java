package com.lms.application.dto.vehicle;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 车辆响应DTO
 */
@Data
@Builder
public class VehicleResponse {
    
    /**
     * 车辆ID
     */
    private Long id;
    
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
     * 车辆类型名称
     */
    private String vehicleTypeName;
    
    /**
     * 车辆品牌
     */
    private String brand;
    
    /**
     * 车辆型号
     */
    private String model;
    
    /**
     * 车辆颜色
     */
    private String color;
    
    /**
     * 发动机号
     */
    private String engineNo;
    
    /**
     * 车架号
     */
    private String vin;
    
    /**
     * 载重量(吨)
     */
    private BigDecimal loadCapacity;
    
    /**
     * 载货体积(立方米)
     */
    private BigDecimal cargoVolume;
    
    /**
     * 燃油类型
     */
    private Integer fuelType;
    
    /**
     * 燃油类型名称
     */
    private String fuelTypeName;
    
    /**
     * 购买日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 购买价格
     */
    private BigDecimal purchasePrice;
    
    /**
     * 驾驶员ID
     */
    private Long driverId;
    
    /**
     * 驾驶员姓名
     */
    private String driverName;
    
    /**
     * 驾驶员电话
     */
    private String driverPhone;
    
    /**
     * 车辆状态
     */
    private Integer status;
    
    /**
     * 车辆状态名称
     */
    private String statusName;
    
    /**
     * 当前位置
     */
    private String currentLocation;
    
    /**
     * 经度
     */
    private BigDecimal longitude;
    
    /**
     * 纬度
     */
    private BigDecimal latitude;
    
    /**
     * 总里程(公里)
     */
    private BigDecimal totalMileage;
    
    /**
     * 年检到期日期
     */
    private LocalDate inspectionExpireDate;
    
    /**
     * 保险到期日期
     */
    private LocalDate insuranceExpireDate;
    
    /**
     * 是否即将年检到期
     */
    private Boolean isInspectionExpiringSoon;
    
    /**
     * 是否即将保险到期
     */
    private Boolean isInsuranceExpiringSoon;
    
    /**
     * 是否年检已过期
     */
    private Boolean isInspectionExpired;
    
    /**
     * 是否保险已过期
     */
    private Boolean isInsuranceExpired;
    
    /**
     * 备注
     */
    private String remark;
    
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
