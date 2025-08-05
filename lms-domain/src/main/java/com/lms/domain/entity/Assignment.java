package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 任务分配实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_assignment", indexes = {
    @Index(name = "idx_order_id", columnList = "order_id"),
    @Index(name = "idx_truck_id", columnList = "truck_id"),
    @Index(name = "idx_driver_id", columnList = "driver_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_actual_start_time", columnList = "actual_start_time")
})
public class Assignment extends BaseEntity {
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    /**
     * 订单关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    private Order order;
    
    /**
     * 车辆ID
     */
    @NotNull(message = "车辆ID不能为空")
    @Column(name = "truck_id", nullable = false)
    private Long truckId;
    
    /**
     * 车辆关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "truck_id", insertable = false, updatable = false)
    private Truck truck;
    
    /**
     * 司机ID
     */
    @NotNull(message = "司机ID不能为空")
    @Column(name = "driver_id", nullable = false)
    private Long driverId;
    
    /**
     * 司机关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", insertable = false, updatable = false)
    private Driver driver;
    
    /**
     * 计划开始时间
     */
    @Column(name = "planned_start_time")
    private LocalDateTime plannedStartTime;
    
    /**
     * 实际开始时间
     */
    @Column(name = "actual_start_time")
    private LocalDateTime actualStartTime;
    
    /**
     * 计划结束时间
     */
    @Column(name = "planned_end_time")
    private LocalDateTime plannedEndTime;
    
    /**
     * 实际结束时间
     */
    @Column(name = "actual_end_time")
    private LocalDateTime actualEndTime;
    
    /**
     * 任务状态：1-已分配，2-进行中，3-已完成，4-已取消
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 预计距离(km)
     */
    @Column(name = "estimated_distance", precision = 10, scale = 2)
    private java.math.BigDecimal estimatedDistance;
    
    /**
     * 实际距离(km)
     */
    @Column(name = "actual_distance", precision = 10, scale = 2)
    private java.math.BigDecimal actualDistance;
    
    /**
     * 预计耗时(分钟)
     */
    @Column(name = "estimated_duration")
    private Integer estimatedDuration;
    
    /**
     * 实际耗时(分钟)
     */
    @Column(name = "actual_duration")
    private Integer actualDuration;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 任务状态枚举
     */
    public enum Status {
        ASSIGNED(1, "已分配"),
        IN_PROGRESS(2, "进行中"),
        COMPLETED(3, "已完成"),
        CANCELLED(4, "已取消");
        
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
     * 开始任务
     */
    public void startTask() {
        if (!Status.ASSIGNED.getCode().equals(this.status)) {
            throw new IllegalStateException("只有已分配状态的任务才能开始");
        }
        this.status = Status.IN_PROGRESS.getCode();
        this.actualStartTime = LocalDateTime.now();
    }
    
    /**
     * 完成任务
     */
    public void completeTask() {
        if (!Status.IN_PROGRESS.getCode().equals(this.status)) {
            throw new IllegalStateException("只有进行中状态的任务才能完成");
        }
        this.status = Status.COMPLETED.getCode();
        this.actualEndTime = LocalDateTime.now();
        
        // 计算实际耗时
        if (actualStartTime != null) {
            this.actualDuration = (int) java.time.Duration.between(actualStartTime, actualEndTime).toMinutes();
        }
    }
    
    /**
     * 取消任务
     */
    public void cancelTask() {
        if (Status.COMPLETED.getCode().equals(this.status)) {
            throw new IllegalStateException("已完成的任务不能取消");
        }
        this.status = Status.CANCELLED.getCode();
    }
    
    /**
     * 检查任务是否延期
     */
    public boolean isDelayed() {
        if (plannedEndTime == null) {
            return false;
        }
        
        LocalDateTime compareTime = actualEndTime != null ? actualEndTime : LocalDateTime.now();
        return compareTime.isAfter(plannedEndTime);
    }
    
    /**
     * 获取任务进度百分比
     */
    public int getProgressPercentage() {
        switch (Status.values()[status - 1]) {
            case ASSIGNED:
                return 0;
            case IN_PROGRESS:
                return 50;
            case COMPLETED:
                return 100;
            case CANCELLED:
                return 0;
            default:
                return 0;
        }
    }
}
