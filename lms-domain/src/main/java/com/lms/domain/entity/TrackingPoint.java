package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 轨迹跟踪点实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_tracking_point", indexes = {
    @Index(name = "idx_assignment_id", columnList = "assignment_id"),
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_assignment_timestamp", columnList = "assignment_id,timestamp")
})
public class TrackingPoint extends BaseEntity {
    
    /**
     * 任务分配ID
     */
    @NotNull(message = "任务分配ID不能为空")
    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;
    
    /**
     * 任务分配关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", insertable = false, updatable = false)
    private Assignment assignment;
    
    /**
     * 纬度
     */
    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90.0", message = "纬度范围错误")
    @DecimalMax(value = "90.0", message = "纬度范围错误")
    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;
    
    /**
     * 经度
     */
    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180.0", message = "经度范围错误")
    @DecimalMax(value = "180.0", message = "经度范围错误")
    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;
    
    /**
     * 海拔高度(米)
     */
    @Column(name = "altitude", precision = 8, scale = 2)
    private BigDecimal altitude;
    
    /**
     * 速度(km/h)
     */
    @DecimalMin(value = "0.0", message = "速度不能为负数")
    @Column(name = "speed", precision = 6, scale = 2)
    private BigDecimal speed;
    
    /**
     * 方向角(度，0-360)
     */
    @DecimalMin(value = "0.0", message = "方向角不能为负数")
    @DecimalMax(value = "360.0", message = "方向角不能超过360度")
    @Column(name = "direction", precision = 6, scale = 2)
    private BigDecimal direction;
    
    /**
     * GPS精度(米)
     */
    @DecimalMin(value = "0.0", message = "GPS精度不能为负数")
    @Column(name = "accuracy", precision = 6, scale = 2)
    private BigDecimal accuracy;
    
    /**
     * 定位时间戳
     */
    @NotNull(message = "定位时间戳不能为空")
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    /**
     * 地址信息
     */
    @Column(name = "address", length = 500)
    private String address;
    
    /**
     * 里程数(km)
     */
    @DecimalMin(value = "0.0", message = "里程数不能为负数")
    @Column(name = "mileage", precision = 10, scale = 2)
    private BigDecimal mileage;
    
    /**
     * 状态：1-正常，2-停车，3-熄火，4-报警
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 设备ID
     */
    @Column(name = "device_id", length = 50)
    private String deviceId;
    
    /**
     * 信号强度
     */
    @Column(name = "signal_strength")
    private Integer signalStrength;
    
    /**
     * 电池电量百分比
     */
    @DecimalMin(value = "0.0", message = "电池电量不能为负数")
    @DecimalMax(value = "100.0", message = "电池电量不能超过100%")
    @Column(name = "battery_level", precision = 5, scale = 2)
    private BigDecimal batteryLevel;
    
    /**
     * 扩展数据(JSON格式)
     */
    @Column(name = "extra_data", columnDefinition = "TEXT")
    private String extraData;
    
    /**
     * 轨迹点状态枚举
     */
    public enum Status {
        NORMAL(1, "正常"),
        PARKING(2, "停车"),
        ENGINE_OFF(3, "熄火"),
        ALARM(4, "报警");
        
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
     * 检查GPS信号是否良好
     */
    public boolean isGpsSignalGood() {
        return accuracy != null && accuracy.compareTo(BigDecimal.valueOf(10)) <= 0;
    }
    
    /**
     * 检查是否在移动
     */
    public boolean isMoving() {
        return speed != null && speed.compareTo(BigDecimal.valueOf(5)) > 0;
    }
    
    /**
     * 检查电池电量是否低
     */
    public boolean isLowBattery() {
        return batteryLevel != null && batteryLevel.compareTo(BigDecimal.valueOf(20)) < 0;
    }
    
    /**
     * 计算与另一个点的距离(米)
     */
    public double calculateDistanceTo(TrackingPoint other) {
        if (other == null || other.getLatitude() == null || other.getLongitude() == null) {
            return 0.0;
        }
        
        double lat1 = this.latitude.doubleValue();
        double lon1 = this.longitude.doubleValue();
        double lat2 = other.latitude.doubleValue();
        double lon2 = other.longitude.doubleValue();
        
        // 使用Haversine公式计算距离
        double R = 6371000; // 地球半径(米)
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
}
