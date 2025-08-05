package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 仓库实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_warehouse", indexes = {
    @Index(name = "idx_warehouse_code", columnList = "code", unique = true),
    @Index(name = "idx_manager_id", columnList = "manager_id"),
    @Index(name = "idx_status", columnList = "status")
})
public class Warehouse extends BaseEntity {
    
    /**
     * 仓库编码
     */
    @NotBlank(message = "仓库编码不能为空")
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;
    
    /**
     * 仓库名称
     */
    @NotBlank(message = "仓库名称不能为空")
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    /**
     * 仓库地址
     */
    @NotBlank(message = "仓库地址不能为空")
    @Column(name = "address", nullable = false, length = 500)
    private String address;
    
    /**
     * 经度
     */
    @DecimalMin(value = "-180.0", message = "经度范围错误")
    @DecimalMax(value = "180.0", message = "经度范围错误")
    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;
    
    /**
     * 纬度
     */
    @DecimalMin(value = "-90.0", message = "纬度范围错误")
    @DecimalMax(value = "90.0", message = "纬度范围错误")
    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;
    
    /**
     * 仓库管理员ID
     */
    @Column(name = "manager_id")
    private Long managerId;
    
    /**
     * 管理员姓名
     */
    @Column(name = "manager_name", length = 50)
    private String managerName;
    
    /**
     * 管理员电话
     */
    @Column(name = "manager_phone", length = 20)
    private String managerPhone;
    
    /**
     * 仓库容量(m³)
     */
    @DecimalMin(value = "0.00", message = "仓库容量不能为负数")
    @Column(name = "capacity", precision = 12, scale = 2)
    private BigDecimal capacity;
    
    /**
     * 已用容量(m³)
     */
    @DecimalMin(value = "0.00", message = "已用容量不能为负数")
    @Column(name = "used_capacity", precision = 12, scale = 2)
    private BigDecimal usedCapacity = BigDecimal.ZERO;
    
    /**
     * 仓库类型：1-普通仓库，2-冷藏仓库，3-危险品仓库
     */
    @Column(name = "type", nullable = false)
    private Integer type = 1;
    
    /**
     * 仓库状态：0-停用，1-启用，2-维护中
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 仓库类型枚举
     */
    public enum Type {
        NORMAL(1, "普通仓库"),
        COLD(2, "冷藏仓库"),
        DANGEROUS(3, "危险品仓库");
        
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

        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (Type type : values()) {
                if (type.code.equals(code)) {
                    return type.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 仓库状态枚举
     */
    public enum Status {
        DISABLED(0, "停用"),
        ENABLED(1, "启用"),
        MAINTENANCE(2, "维护中");
        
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
     * 计算可用容量
     */
    public BigDecimal getAvailableCapacity() {
        if (capacity == null || usedCapacity == null) {
            return BigDecimal.ZERO;
        }
        return capacity.subtract(usedCapacity);
    }
    
    /**
     * 计算容量使用率
     */
    public BigDecimal getCapacityUsageRate() {
        if (capacity == null || capacity.compareTo(BigDecimal.ZERO) == 0 || usedCapacity == null) {
            return BigDecimal.ZERO;
        }
        return usedCapacity.divide(capacity, 4, java.math.RoundingMode.HALF_UP);
    }
}
