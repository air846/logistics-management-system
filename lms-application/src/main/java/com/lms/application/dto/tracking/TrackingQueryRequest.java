package com.lms.application.dto.tracking;

import lombok.Data;

/**
 * 轨迹查询请求
 */
@Data
public class TrackingQueryRequest {
    
    /**
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 页大小
     */
    private Integer size = 10;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 任务编号
     */
    private String taskNo;
    
    /**
     * 车辆ID
     */
    private Long vehicleId;
    
    /**
     * 驾驶员ID
     */
    private Long driverId;
    
    /**
     * 驾驶员姓名
     */
    private String driverName;
    
    /**
     * 运输状态
     */
    private Integer status;
    
    /**
     * 开始时间
     */
    private String startTime;
    
    /**
     * 结束时间
     */
    private String endTime;
    
    /**
     * 排序字段
     */
    private String sortField = "createdAt";
    
    /**
     * 排序方向
     */
    private String sortDirection = "desc";
}
