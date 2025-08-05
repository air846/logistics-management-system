package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
@Table(name = "lms_truck", indexes = {
    @Index(name = "idx_plate_no", columnList = "plate_no", unique = true),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_type", columnList = "type")
})
public class Truck extends BaseEntity {
    
    /**
     * 车牌号
     */
    @NotBlank(message = "车牌号不能为空")
    @Pattern(regexp = "^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领A-Z]{1}[A-Z]{1}[A-Z0-9]{4}[A-Z0-9挂学警港澳]{1}$", 
             message = "车牌号格式不正确")
    @Column(name = "plate_no", nullable = false, unique = true, length = 20)
    private String plateNo;
    
    /**
     * 车辆品牌
     */
    @Column(name = "brand", length = 50)
    private String brand;
    
    /**
     * 车辆型号
     */
    @Column(name = "model", length = 100)
    private String model;
    
    /**
     * 车辆类型：1-小型货车，2-中型货车，3-大型货车，4-特种车辆
     */
    @Column(name = "type", nullable = false)
    private Integer type;
    
    /**
     * 载重量(吨)
     */
    @DecimalMin(value = "0.00", message = "载重量不能为负数")
    @Column(name = "load_capacity", precision = 8, scale = 2)
    private BigDecimal loadCapacity;
    
    /**
     * 载货体积(m³)
     */
    @DecimalMin(value = "0.00", message = "载货体积不能为负数")
    @Column(name = "volume_capacity", precision = 8, scale = 2)
    private BigDecimal volumeCapacity;
    
    /**
     * 车辆长度(m)
     */
    @DecimalMin(value = "0.00", message = "车辆长度不能为负数")
    @Column(name = "length", precision = 6, scale = 2)
    private BigDecimal length;
    
    /**
     * 车辆宽度(m)
     */
    @DecimalMin(value = "0.00", message = "车辆宽度不能为负数")
    @Column(name = "width", precision = 6, scale = 2)
    private BigDecimal width;
    
    /**
     * 车辆高度(m)
     */
    @DecimalMin(value = "0.00", message = "车辆高度不能为负数")
    @Column(name = "height", precision = 6, scale = 2)
    private BigDecimal height;
    
    /**
     * 燃料类型：1-汽油，2-柴油，3-电动，4-混合动力
     */
    @Column(name = "fuel_type")
    private Integer fuelType;
    
    /**
     * 购买日期
     */
    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
    
    /**
     * 行驶里程(km)
     */
    @DecimalMin(value = "0.00", message = "行驶里程不能为负数")
    @Column(name = "mileage", precision = 10, scale = 2)
    private BigDecimal mileage = BigDecimal.ZERO;
    
    /**
     * 保险到期日期
     */
    @Column(name = "insurance_expiry_date")
    private LocalDate insuranceExpiryDate;
    
    /**
     * 年检到期日期
     */
    @Column(name = "inspection_expiry_date")
    private LocalDate inspectionExpiryDate;
    
    /**
     * 车辆状态：1-可用，2-使用中，3-维修中，4-停用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 车辆类型枚举
     */
    public enum Type {
        SMALL(1, "小型货车"),
        MEDIUM(2, "中型货车"),
        LARGE(3, "大型货车"),
        SPECIAL(4, "特种车辆");
        
        private final Integer code;
        private final String desc;
        
        Type(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
    
    /**
     * 燃料类型枚举
     */
    public enum FuelType {
        GASOLINE(1, "汽油"),
        DIESEL(2, "柴油"),
        ELECTRIC(3, "电动"),
        HYBRID(4, "混合动力");
        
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
    }
    
    /**
     * 车辆状态枚举
     */
    public enum Status {
        AVAILABLE(1, "可用"),
        IN_USE(2, "使用中"),
        MAINTENANCE(3, "维修中"),
        DISABLED(4, "停用");
        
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
    }
    
    /**
     * 检查是否可用
     */
    public boolean isAvailable() {
        return Status.AVAILABLE.getCode().equals(this.status);
    }
    
    /**
     * 检查保险是否即将到期（30天内）
     */
    public boolean isInsuranceExpiringSoon() {
        if (insuranceExpiryDate == null) {
            return false;
        }
        return insuranceExpiryDate.isBefore(LocalDate.now().plusDays(30));
    }
    
    /**
     * 检查年检是否即将到期（30天内）
     */
    public boolean isInspectionExpiringSoon() {
        if (inspectionExpiryDate == null) {
            return false;
        }
        return inspectionExpiryDate.isBefore(LocalDate.now().plusDays(30));
    }
}
