package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运输任务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_transport_task", indexes = {
    @Index(name = "idx_task_no", columnList = "task_no", unique = true),
    @Index(name = "idx_order_id", columnList = "order_id"),
    @Index(name = "idx_order_no", columnList = "order_no"),
    @Index(name = "idx_vehicle_id", columnList = "vehicle_id"),
    @Index(name = "idx_driver_id", columnList = "driver_id"),
    @Index(name = "idx_status", columnList = "status")
})
public class TransportTask extends BaseEntity {
    
    /**
     * 任务编号
     */
    @NotBlank(message = "任务编号不能为空")
    @Column(name = "task_no", nullable = false, unique = true, length = 32)
    private String taskNo;
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    @Column(name = "order_no", nullable = false, length = 32)
    private String orderNo;
    
    /**
     * 车辆ID
     */
    @Column(name = "vehicle_id")
    private Long vehicleId;
    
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
     * 起始地点
     */
    @Column(name = "start_location", length = 200)
    private String startLocation;
    
    /**
     * 目的地点
     */
    @Column(name = "end_location", length = 200)
    private String endLocation;
    
    /**
     * 起始经度
     */
    @Column(name = "start_longitude", precision = 10, scale = 7)
    private BigDecimal startLongitude;
    
    /**
     * 起始纬度
     */
    @Column(name = "start_latitude", precision = 10, scale = 7)
    private BigDecimal startLatitude;
    
    /**
     * 目的经度
     */
    @Column(name = "end_longitude", precision = 10, scale = 7)
    private BigDecimal endLongitude;
    
    /**
     * 目的纬度
     */
    @Column(name = "end_latitude", precision = 10, scale = 7)
    private BigDecimal endLatitude;
    
    /**
     * 计划发车时间
     */
    @Column(name = "planned_start_time")
    private LocalDateTime plannedStartTime;
    
    /**
     * 实际发车时间
     */
    @Column(name = "actual_start_time")
    private LocalDateTime actualStartTime;
    
    /**
     * 计划到达时间
     */
    @Column(name = "planned_arrival_time")
    private LocalDateTime plannedArrivalTime;
    
    /**
     * 预计到达时间
     */
    @Column(name = "estimated_arrival_time")
    private LocalDateTime estimatedArrivalTime;
    
    /**
     * 实际到达时间
     */
    @Column(name = "actual_arrival_time")
    private LocalDateTime actualArrivalTime;
    
    /**
     * 运输距离(公里)
     */
    @Column(name = "distance", precision = 10, scale = 2)
    private BigDecimal distance;
    
    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    @Column(name = "status", nullable = false)
    private Integer status;
    
    /**
     * 运输进度(0-100)
     */
    @Column(name = "progress")
    private Integer progress;
    
    /**
     * 当前位置
     */
    @Column(name = "current_location", length = 200)
    private String currentLocation;
    
    /**
     * 当前经度
     */
    @Column(name = "current_longitude", precision = 10, scale = 7)
    private BigDecimal currentLongitude;
    
    /**
     * 当前纬度
     */
    @Column(name = "current_latitude", precision = 10, scale = 7)
    private BigDecimal currentLatitude;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 运输任务状态枚举
     */
    public enum Status {
        PENDING(1, "待发车"),
        IN_TRANSIT(2, "运输中"),
        ARRIVED(3, "已到达"),
        COMPLETED(4, "已完成"),
        EXCEPTION(5, "异常");
        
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
}
