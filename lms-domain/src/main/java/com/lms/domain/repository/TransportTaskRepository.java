package com.lms.domain.repository;

import com.lms.domain.entity.TransportTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 运输任务仓储接口
 */
@Repository
public interface TransportTaskRepository extends JpaRepository<TransportTask, Long>, JpaSpecificationExecutor<TransportTask> {
    
    /**
     * 根据ID查询未删除的运输任务
     */
    Optional<TransportTask> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据任务编号查询运输任务
     */
    Optional<TransportTask> findByTaskNoAndDeletedFalse(String taskNo);
    
    /**
     * 根据订单号查询运输任务
     */
    Optional<TransportTask> findByOrderNoAndDeletedFalse(String orderNo);
    
    /**
     * 根据订单ID查询运输任务
     */
    Optional<TransportTask> findByOrderIdAndDeletedFalse(Long orderId);
    
    /**
     * 根据车辆ID查询运输任务列表
     */
    List<TransportTask> findByVehicleIdAndDeletedFalseOrderByCreatedAtDesc(Long vehicleId);
    
    /**
     * 根据驾驶员ID查询运输任务列表
     */
    List<TransportTask> findByDriverIdAndDeletedFalseOrderByCreatedAtDesc(Long driverId);
    
    /**
     * 根据状态查询运输任务列表
     */
    List<TransportTask> findByStatusAndDeletedFalseOrderByCreatedAtDesc(Integer status);
    
    /**
     * 查询所有运输中的任务
     */
    @Query("SELECT t FROM TransportTask t WHERE t.status = 2 AND t.deleted = false ORDER BY t.createdAt DESC")
    List<TransportTask> findAllInTransitTasks();
    
    /**
     * 查询指定时间范围内的运输任务
     */
    @Query("SELECT t FROM TransportTask t WHERE t.deleted = false AND t.actualStartTime BETWEEN :startTime AND :endTime ORDER BY t.actualStartTime DESC")
    List<TransportTask> findTasksByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询超时未到达的任务
     */
    @Query("SELECT t FROM TransportTask t WHERE t.deleted = false AND t.status = 2 AND t.estimatedArrivalTime < :currentTime")
    List<TransportTask> findOverdueTasks(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 统计运输任务总数
     */
    @Query("SELECT COUNT(t) FROM TransportTask t WHERE t.deleted = false")
    long countByDeletedFalse();
    
    /**
     * 根据状态统计任务数量
     */
    @Query("SELECT COUNT(t) FROM TransportTask t WHERE t.status = :status AND t.deleted = false")
    long countByStatusAndDeletedFalse(@Param("status") Integer status);
    
    /**
     * 检查任务编号是否存在
     */
    boolean existsByTaskNoAndDeletedFalse(String taskNo);
    
    /**
     * 检查订单是否已有运输任务
     */
    boolean existsByOrderIdAndDeletedFalse(Long orderId);
    
    /**
     * 查询驾驶员当前进行中的任务
     */
    @Query("SELECT t FROM TransportTask t WHERE t.driverId = :driverId AND t.status IN (1, 2) AND t.deleted = false")
    List<TransportTask> findActiveTasksByDriverId(@Param("driverId") Long driverId);
    
    /**
     * 查询车辆当前进行中的任务
     */
    @Query("SELECT t FROM TransportTask t WHERE t.vehicleId = :vehicleId AND t.status IN (1, 2) AND t.deleted = false")
    List<TransportTask> findActiveTasksByVehicleId(@Param("vehicleId") Long vehicleId);
}
