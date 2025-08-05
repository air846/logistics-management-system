package com.lms.application.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计响应DTO
 */
@Data
@Builder
public class DashboardStatsResponse {
    
    /**
     * 总订单数
     */
    private Long totalOrders;
    
    /**
     * 今日订单数
     */
    private Long todayOrders;
    
    /**
     * 本月订单数
     */
    private Long thisMonthOrders;
    
    /**
     * 总收入
     */
    private BigDecimal totalRevenue;
    
    /**
     * 本月收入
     */
    private BigDecimal thisMonthRevenue;
    
    /**
     * 车辆总数
     */
    private Long totalVehicles;
    
    /**
     * 仓库总数
     */
    private Long totalWarehouses;
    
    /**
     * 订单状态统计
     */
    private List<StatusStats> orderStatusStats;
    
    /**
     * 最近7天订单趋势
     */
    private List<TrendData> orderTrend;
    
    /**
     * 最近7天收入趋势
     */
    private List<TrendData> revenueTrend;
    
    /**
     * 状态统计
     */
    @Data
    @Builder
    public static class StatusStats {
        private String name;
        private Long count;
        private String color;
    }
    
    /**
     * 趋势数据
     */
    @Data
    @Builder
    public static class TrendData {
        private String date;
        private Long value;
        private BigDecimal amount;
    }
}
