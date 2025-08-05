package com.lms.application.dto.tracking;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 轨迹响应
 */
@Data
@Builder
public class TrackingResponse {
    
    /**
     * 任务ID
     */
    private Long taskId;
    
    /**
     * 任务编号
     */
    private String taskNo;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 运输路线
     */
    private String route;
    
    /**
     * 起始地点
     */
    private String startLocation;
    
    /**
     * 目的地点
     */
    private String endLocation;
    
    /**
     * 当前位置
     */
    private String currentLocation;
    
    /**
     * 当前经度
     */
    private BigDecimal currentLongitude;
    
    /**
     * 当前纬度
     */
    private BigDecimal currentLatitude;
    
    /**
     * 运输状态
     */
    private Integer status;
    
    /**
     * 状态名称
     */
    private String statusName;
    
    /**
     * 运输进度
     */
    private Integer progress;
    
    /**
     * 车辆信息
     */
    private VehicleInfo vehicle;
    
    /**
     * 驾驶员姓名
     */
    private String driverName;
    
    /**
     * 驾驶员电话
     */
    private String driverPhone;
    
    /**
     * 计划发车时间
     */
    private LocalDateTime plannedStartTime;
    
    /**
     * 实际发车时间
     */
    private LocalDateTime actualStartTime;
    
    /**
     * 预计到达时间
     */
    private LocalDateTime estimatedArrivalTime;
    
    /**
     * 实际到达时间
     */
    private LocalDateTime actualArrivalTime;
    
    /**
     * 运输距离
     */
    private BigDecimal distance;
    
    /**
     * 轨迹点列表
     */
    private List<TrackingPointInfo> trackingPoints;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 车辆信息
     */
    @Data
    @Builder
    public static class VehicleInfo {
        private Long id;
        private String vehicleNo;
        private String licensePlate;
        private String vehicleTypeName;
        private String brand;
        private String model;
        private String driverName;
        private String driverPhone;
        private String statusName;
    }
    
    /**
     * 轨迹点信息
     */
    @Data
    @Builder
    public static class TrackingPointInfo {
        private LocalDateTime time;
        private String location;
        private String description;
        private BigDecimal longitude;
        private BigDecimal latitude;
        private BigDecimal speed;
        private Boolean isCompleted;
        private Integer pointType;
    }
}
