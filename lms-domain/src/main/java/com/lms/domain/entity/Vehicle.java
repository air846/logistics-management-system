package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 车辆实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_vehicle", indexes = {
    @Index(name = "idx_vehicle_no", columnList = "vehicle_no", unique = true),
    @Index(name = "idx_license_plate", columnList = "license_plate", unique = true),
    @Index(name = "idx_driver_id", columnList = "driver_id"),
    @Index(name = "idx_vehicle_type", columnList = "vehicle_type"),
    @Index(name = "idx_status", columnList = "status")
})
public class Vehicle extends BaseEntity {
    
    /**
     * 车辆编号
     */
    @NotBlank(message = "车辆编号不能为空")
    @Column(name = "vehicle_no", nullable = false, unique = true, length = 32)
    private String vehicleNo;
    
    /**
     * 车牌号
     */
    @NotBlank(message = "车牌号不能为空")
    @Column(name = "license_plate", nullable = false, unique = true, length = 20)
    private String licensePlate;
    
    /**
     * 车辆类型
     */
    @NotNull(message = "车辆类型不能为空")
    @Column(name = "vehicle_type", nullable = false)
    private Integer vehicleType;
    
    /**
     * 车辆品牌
     */
    @Column(name = "brand", length = 50)
    private String brand;
    
    /**
     * 车辆型号
     */
    @Column(name = "model", length = 50)
    private String model;
    
    /**
     * 车辆颜色
     */
    @Column(name = "color", length = 20)
    private String color;
    
    /**
     * 发动机号
     */
    @Column(name = "engine_no", length = 50)
    private String engineNo;
    
    /**
     * 车架号
     */
    @Column(name = "vin", length = 50)
    private String vin;
    
    /**
     * 载重量(吨)
     */
    @Column(name = "load_capacity", precision = 8, scale = 2)
    private BigDecimal loadCapacity;
    
    /**
     * 载货体积(立方米)
     */
    @Column(name = "cargo_volume", precision = 8, scale = 2)
    private BigDecimal cargoVolume;
    
    /**
     * 燃油类型
     */
    @Column(name = "fuel_type")
    private Integer fuelType;
    
    /**
     * 购买日期
     */
    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
    
    /**
     * 购买价格
     */
    @Column(name = "purchase_price", precision = 12, scale = 2)
    private BigDecimal purchasePrice;
    
    /**
     * 驾驶员ID
     */
    @Column(name = "driver_id")
    private Long driverId;
    
    /**
     * 驾驶员姓名
     */
    @Column(name = "driver_name", length = 50)
    private String driverName;
    
    /**
     * 驾驶员电话
     */
    @Column(name = "driver_phone", length = 20)
    private String driverPhone;
    
    /**
     * 车辆状态
     */
    @NotNull(message = "车辆状态不能为空")
    @Column(name = "status", nullable = false)
    private Integer status;
    
    /**
     * 当前位置
     */
    @Column(name = "current_location", length = 200)
    private String currentLocation;
    
    /**
     * 经度
     */
    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;
    
    /**
     * 纬度
     */
    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;
    
    /**
     * 总里程(公里)
     */
    @Column(name = "total_mileage", precision = 10, scale = 2)
    private BigDecimal totalMileage;
    
    /**
     * 年检到期日期
     */
    @Column(name = "inspection_expire_date")
    private LocalDate inspectionExpireDate;
    
    /**
     * 保险到期日期
     */
    @Column(name = "insurance_expire_date")
    private LocalDate insuranceExpireDate;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 车辆类型枚举
     */
    public enum VehicleType {
        SMALL_TRUCK(1, "小型货车"),
        MEDIUM_TRUCK(2, "中型货车"),
        LARGE_TRUCK(3, "大型货车"),
        VAN(4, "厢式货车"),
        REFRIGERATED(5, "冷藏车"),
        DANGEROUS_GOODS(6, "危险品运输车");
        
        private final Integer code;
        private final String desc;
        
        VehicleType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (VehicleType type : values()) {
                if (type.code.equals(code)) {
                    return type.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 燃油类型枚举
     */
    public enum FuelType {
        GASOLINE(1, "汽油"),
        DIESEL(2, "柴油"),
        ELECTRIC(3, "电动"),
        HYBRID(4, "混合动力"),
        LNG(5, "液化天然气"),
        CNG(6, "压缩天然气");
        
        private final Integer code;
        private final String desc;
        
        FuelType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (FuelType type : values()) {
                if (type.code.equals(code)) {
                    return type.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 车辆状态枚举
     */
    public enum Status {
        AVAILABLE(1, "可用"),
        IN_USE(2, "使用中"),
        MAINTENANCE(3, "维修中"),
        OUT_OF_SERVICE(4, "停用"),
        INSPECTION(5, "年检中");
        
        private final Integer code;
        private final String desc;
        
        Status(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (Status status : values()) {
                if (status.code.equals(code)) {
                    return status.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 判断是否即将年检到期（30天内）
     */
    public boolean isInspectionExpiringSoon() {
        if (inspectionExpireDate == null) {
            return false;
        }
        return inspectionExpireDate.isBefore(LocalDate.now().plusDays(30));
    }
    
    /**
     * 判断是否即将保险到期（30天内）
     */
    public boolean isInsuranceExpiringSoon() {
        if (insuranceExpireDate == null) {
            return false;
        }
        return insuranceExpireDate.isBefore(LocalDate.now().plusDays(30));
    }
    
    /**
     * 判断年检是否已过期
     */
    public boolean isInspectionExpired() {
        if (inspectionExpireDate == null) {
            return false;
        }
        return inspectionExpireDate.isBefore(LocalDate.now());
    }
    
    /**
     * 判断保险是否已过期
     */
    public boolean isInsuranceExpired() {
        if (insuranceExpireDate == null) {
            return false;
        }
        return insuranceExpireDate.isBefore(LocalDate.now());
    }
}
