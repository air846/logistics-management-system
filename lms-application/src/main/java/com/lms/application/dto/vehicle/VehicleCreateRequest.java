package com.lms.application.dto.vehicle;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 车辆创建请求DTO
 */
@Data
public class VehicleCreateRequest {
    
    /**
     * 车辆编号
     */
    @NotBlank(message = "车辆编号不能为空")
    private String vehicleNo;
    
    /**
     * 车牌号
     */
    @NotBlank(message = "车牌号不能为空")
    private String licensePlate;
    
    /**
     * 车辆类型
     */
    @NotNull(message = "车辆类型不能为空")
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
    @DecimalMin(value = "0", message = "载重量不能为负数")
    private BigDecimal loadCapacity;
    
    /**
     * 载货体积(立方米)
     */
    @DecimalMin(value = "0", message = "载货体积不能为负数")
    private BigDecimal cargoVolume;
    
    /**
     * 燃油类型
     */
    private Integer fuelType;
    
    /**
     * 购买日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 购买价格
     */
    @DecimalMin(value = "0", message = "购买价格不能为负数")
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
    @DecimalMin(value = "0", message = "总里程不能为负数")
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
     * 备注
     */
    private String remark;
}
