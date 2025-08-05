package com.lms.application.service;

import com.lms.application.dto.dashboard.DashboardStatsResponse;
import com.lms.domain.entity.Order;
import com.lms.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 仪表盘服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final OrderRepository orderRepository;
    
    /**
     * 获取仪表盘统计数据
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        // 订单统计
        long totalOrders = orderRepository.countByDeletedFalse();
        long todayOrders = orderRepository.countTodayOrders();
        long thisMonthOrders = orderRepository.countThisMonthOrders();
        
        // 模拟收入数据（实际应该从订单表计算）
        BigDecimal totalRevenue = BigDecimal.valueOf(2345678.50);
        BigDecimal thisMonthRevenue = BigDecimal.valueOf(156789.20);
        
        // 模拟车辆和仓库数据
        long totalVehicles = 56L;
        long totalWarehouses = 8L;
        
        // 订单状态统计
        List<DashboardStatsResponse.StatusStats> statusStats = buildOrderStatusStats();
        
        // 最近7天趋势数据
        List<DashboardStatsResponse.TrendData> orderTrend = buildOrderTrend();
        List<DashboardStatsResponse.TrendData> revenueTrend = buildRevenueTrend();
        
        return DashboardStatsResponse.builder()
                .totalOrders(totalOrders)
                .todayOrders(todayOrders)
                .thisMonthOrders(thisMonthOrders)
                .totalRevenue(totalRevenue)
                .thisMonthRevenue(thisMonthRevenue)
                .totalVehicles(totalVehicles)
                .totalWarehouses(totalWarehouses)
                .orderStatusStats(statusStats)
                .orderTrend(orderTrend)
                .revenueTrend(revenueTrend)
                .build();
    }
    
    /**
     * 构建订单状态统计
     */
    private List<DashboardStatsResponse.StatusStats> buildOrderStatusStats() {
        List<DashboardStatsResponse.StatusStats> stats = new ArrayList<>();
        
        // 实际应该从数据库查询，这里使用模拟数据
        stats.add(DashboardStatsResponse.StatusStats.builder()
                .name("待处理").count(15L).color("#E6A23C").build());
        stats.add(DashboardStatsResponse.StatusStats.builder()
                .name("已确认").count(32L).color("#409EFF").build());
        stats.add(DashboardStatsResponse.StatusStats.builder()
                .name("运输中").count(28L).color("#67C23A").build());
        stats.add(DashboardStatsResponse.StatusStats.builder()
                .name("已完成").count(156L).color("#909399").build());
        stats.add(DashboardStatsResponse.StatusStats.builder()
                .name("已取消").count(8L).color("#F56C6C").build());
        
        return stats;
    }
    
    /**
     * 构建订单趋势数据
     */
    private List<DashboardStatsResponse.TrendData> buildOrderTrend() {
        List<DashboardStatsResponse.TrendData> trend = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            Long value = 20L + random.nextInt(30); // 20-50之间的随机数
            
            trend.add(DashboardStatsResponse.TrendData.builder()
                    .date(dateStr)
                    .value(value)
                    .build());
        }
        
        return trend;
    }
    
    /**
     * 构建收入趋势数据
     */
    private List<DashboardStatsResponse.TrendData> buildRevenueTrend() {
        List<DashboardStatsResponse.TrendData> trend = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            BigDecimal amount = BigDecimal.valueOf(5000 + random.nextInt(10000)); // 5000-15000之间
            
            trend.add(DashboardStatsResponse.TrendData.builder()
                    .date(dateStr)
                    .amount(amount)
                    .build());
        }
        
        return trend;
    }
}
