package com.lms.application.service;

import com.lms.application.dto.tracking.TrackingQueryRequest;
import com.lms.application.dto.tracking.TrackingResponse;
import com.lms.common.response.PageResponse;
import com.lms.domain.entity.TransportTask;
import com.lms.domain.entity.TrackingPoint;
import com.lms.domain.repository.TransportTaskRepository;
import com.lms.domain.repository.TrackingPointRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 轨迹跟踪服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {
    
    private final TransportTaskRepository transportTaskRepository;
    private final TrackingPointRepository trackingPointRepository;
    
    /**
     * 分页查询轨迹列表
     */
    public PageResponse<TrackingResponse> queryTracking(TrackingQueryRequest request) {
        // 构建查询条件
        Specification<TransportTask> spec = buildSpecification(request);
        
        // 构建分页和排序
        Sort sort = buildSort(request.getSortField(), request.getSortDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        
        // 执行查询
        Page<TransportTask> page = transportTaskRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<TrackingResponse> responses = page.getContent().stream()
                .map(this::convertToResponse)
                .toList();
        
        return PageResponse.of(
                responses,
                page.getTotalElements(),
                (long) request.getPage(),
                (long) request.getSize()
        );
    }
    
    /**
     * 根据订单号获取轨迹详情
     */
    public Optional<TrackingResponse> getTrackingByOrderNo(String orderNo) {
        return transportTaskRepository.findByOrderNoAndDeletedFalse(orderNo)
                .map(this::convertToDetailResponse);
    }
    
    /**
     * 根据任务编号获取轨迹详情
     */
    public Optional<TrackingResponse> getTrackingByTaskNo(String taskNo) {
        return transportTaskRepository.findByTaskNoAndDeletedFalse(taskNo)
                .map(this::convertToDetailResponse);
    }
    
    /**
     * 获取所有运输中的任务
     */
    public List<TrackingResponse> getInTransitTasks() {
        return transportTaskRepository.findAllInTransitTasks().stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * 构建查询条件
     */
    private Specification<TransportTask> buildSpecification(TrackingQueryRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 基础条件：未删除
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            
            // 订单号
            if (StringUtils.hasText(request.getOrderNo())) {
                predicates.add(criteriaBuilder.like(root.get("orderNo"), "%" + request.getOrderNo() + "%"));
            }
            
            // 任务编号
            if (StringUtils.hasText(request.getTaskNo())) {
                predicates.add(criteriaBuilder.like(root.get("taskNo"), "%" + request.getTaskNo() + "%"));
            }
            
            // 车辆ID
            if (request.getVehicleId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("vehicleId"), request.getVehicleId()));
            }
            
            // 驾驶员ID
            if (request.getDriverId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("driverId"), request.getDriverId()));
            }
            
            // 驾驶员姓名
            if (StringUtils.hasText(request.getDriverName())) {
                predicates.add(criteriaBuilder.like(root.get("driverName"), "%" + request.getDriverName() + "%"));
            }
            
            // 运输状态
            if (request.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            
            // 时间范围
            if (StringUtils.hasText(request.getStartTime())) {
                LocalDateTime startTime = LocalDateTime.parse(request.getStartTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("actualStartTime"), startTime));
            }
            
            if (StringUtils.hasText(request.getEndTime())) {
                LocalDateTime endTime = LocalDateTime.parse(request.getEndTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("actualStartTime"), endTime));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
    
    /**
     * 构建排序
     */
    private Sort buildSort(String sortField, String sortDirection) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, sortField);
    }
    
    /**
     * 转换为响应DTO
     */
    private TrackingResponse convertToResponse(TransportTask task) {
        return TrackingResponse.builder()
                .taskId(task.getId())
                .taskNo(task.getTaskNo())
                .orderNo(task.getOrderNo())
                .route(task.getStartLocation() + " → " + task.getEndLocation())
                .startLocation(task.getStartLocation())
                .endLocation(task.getEndLocation())
                .currentLocation(task.getCurrentLocation())
                .currentLongitude(task.getCurrentLongitude())
                .currentLatitude(task.getCurrentLatitude())
                .status(task.getStatus())
                .statusName(TransportTask.Status.getNameByCode(task.getStatus()))
                .progress(task.getProgress())
                .driverName(task.getDriverName())
                .driverPhone(task.getDriverPhone())
                .plannedStartTime(task.getPlannedStartTime())
                .actualStartTime(task.getActualStartTime())
                .estimatedArrivalTime(task.getEstimatedArrivalTime())
                .actualArrivalTime(task.getActualArrivalTime())
                .distance(task.getDistance())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
    
    /**
     * 转换为详细响应DTO（包含轨迹点）
     */
    private TrackingResponse convertToDetailResponse(TransportTask task) {
        TrackingResponse response = convertToResponse(task);
        
        // 添加轨迹点信息（这里使用模拟数据，实际应该从数据库查询）
        List<TrackingResponse.TrackingPointInfo> trackingPoints = createMockTrackingPoints(task);
        response.setTrackingPoints(trackingPoints);
        
        // 添加车辆信息（模拟数据）
        TrackingResponse.VehicleInfo vehicle = TrackingResponse.VehicleInfo.builder()
                .id(task.getVehicleId())
                .vehicleNo("VH00" + task.getVehicleId())
                .licensePlate("京A1234" + task.getVehicleId())
                .vehicleTypeName("小型货车")
                .brand("东风")
                .model("DFA1040SJ11D2")
                .driverName(task.getDriverName())
                .driverPhone(task.getDriverPhone())
                .statusName("使用中")
                .build();
        response.setVehicle(vehicle);
        
        return response;
    }
    
    /**
     * 创建模拟轨迹点数据
     */
    private List<TrackingResponse.TrackingPointInfo> createMockTrackingPoints(TransportTask task) {
        List<TrackingResponse.TrackingPointInfo> points = new ArrayList<>();
        
        // 根据任务状态生成不同的轨迹点
        LocalDateTime baseTime = task.getActualStartTime() != null ? task.getActualStartTime() : LocalDateTime.now().minusHours(8);
        
        points.add(TrackingResponse.TrackingPointInfo.builder()
                .time(baseTime)
                .location(task.getStartLocation())
                .description("订单已发货")
                .longitude(task.getStartLongitude())
                .latitude(task.getStartLatitude())
                .speed(BigDecimal.ZERO)
                .isCompleted(true)
                .pointType(2)
                .build());
        
        if (task.getStatus() >= 2) {
            points.add(TrackingResponse.TrackingPointInfo.builder()
                    .time(baseTime.plusHours(2))
                    .location("运输途中")
                    .description("运输途中")
                    .longitude(task.getCurrentLongitude())
                    .latitude(task.getCurrentLatitude())
                    .speed(BigDecimal.valueOf(60))
                    .isCompleted(true)
                    .pointType(1)
                    .build());
        }
        
        if (task.getStatus() >= 3) {
            points.add(TrackingResponse.TrackingPointInfo.builder()
                    .time(task.getActualArrivalTime() != null ? task.getActualArrivalTime() : baseTime.plusHours(8))
                    .location(task.getEndLocation())
                    .description("已到达目的地")
                    .longitude(task.getEndLongitude())
                    .latitude(task.getEndLatitude())
                    .speed(BigDecimal.ZERO)
                    .isCompleted(true)
                    .pointType(2)
                    .build());
        }
        
        return points;
    }
}
