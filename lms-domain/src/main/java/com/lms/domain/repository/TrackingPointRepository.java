package com.lms.domain.repository;

import com.lms.domain.entity.TrackingPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 轨迹点仓储接口
 */
@Repository
public interface TrackingPointRepository extends JpaRepository<TrackingPoint, Long> {
    
    /**
     * 根据任务分配ID查询轨迹点列表
     */
    List<TrackingPoint> findByAssignmentIdOrderByTimestampDesc(Long assignmentId);
    
    /**
     * 根据任务分配ID和时间范围查询轨迹点
     */
    @Query("SELECT tp FROM TrackingPoint tp WHERE tp.assignmentId = :assignmentId AND tp.timestamp BETWEEN :startTime AND :endTime ORDER BY tp.timestamp ASC")
    List<TrackingPoint> findByAssignmentIdAndTimeRange(@Param("assignmentId") Long assignmentId, 
                                                      @Param("startTime") LocalDateTime startTime, 
                                                      @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取任务的最新轨迹点
     */
    @Query("SELECT tp FROM TrackingPoint tp WHERE tp.assignmentId = :assignmentId ORDER BY tp.timestamp DESC LIMIT 1")
    TrackingPoint findLatestByAssignmentId(@Param("assignmentId") Long assignmentId);
    
    /**
     * 根据状态查询轨迹点
     */
    List<TrackingPoint> findByStatusOrderByTimestampDesc(Integer status);
    
    /**
     * 查询指定时间之后的轨迹点
     */
    @Query("SELECT tp FROM TrackingPoint tp WHERE tp.assignmentId = :assignmentId AND tp.timestamp > :afterTime ORDER BY tp.timestamp ASC")
    List<TrackingPoint> findByAssignmentIdAfterTime(@Param("assignmentId") Long assignmentId, 
                                                   @Param("afterTime") LocalDateTime afterTime);
    
    /**
     * 统计任务的轨迹点数量
     */
    long countByAssignmentId(Long assignmentId);
    
    /**
     * 删除指定时间之前的轨迹点
     */
    void deleteByTimestampBefore(LocalDateTime beforeTime);
    
    /**
     * 查询异常轨迹点
     */
    @Query("SELECT tp FROM TrackingPoint tp WHERE tp.status = 4 ORDER BY tp.timestamp DESC")
    List<TrackingPoint> findAlarmPoints();
    
    /**
     * 查询低电量轨迹点
     */
    @Query("SELECT tp FROM TrackingPoint tp WHERE tp.batteryLevel < 20 ORDER BY tp.timestamp DESC")
    List<TrackingPoint> findLowBatteryPoints();
}
