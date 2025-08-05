package com.lms.domain.repository;

import com.lms.domain.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 车辆仓储接口
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    
    /**
     * 根据ID查询未删除的车辆
     */
    Optional<Vehicle> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据车辆编号查询车辆
     */
    Optional<Vehicle> findByVehicleNoAndDeletedFalse(String vehicleNo);
    
    /**
     * 根据车牌号查询车辆
     */
    Optional<Vehicle> findByLicensePlateAndDeletedFalse(String licensePlate);
    
    /**
     * 根据驾驶员ID查询车辆
     */
    Optional<Vehicle> findByDriverIdAndDeletedFalse(Long driverId);
    
    /**
     * 根据状态查询车辆列表
     */
    List<Vehicle> findByStatusAndDeletedFalseOrderByCreatedAtDesc(Integer status);
    
    /**
     * 根据车辆类型查询车辆列表
     */
    List<Vehicle> findByVehicleTypeAndDeletedFalseOrderByCreatedAtDesc(Integer vehicleType);
    
    /**
     * 查询所有可用车辆
     */
    @Query("SELECT v FROM Vehicle v WHERE v.status = 1 AND v.deleted = false ORDER BY v.createdAt DESC")
    List<Vehicle> findAllAvailableVehicles();
    
    /**
     * 查询即将年检到期的车辆（30天内）
     */
    @Query("SELECT v FROM Vehicle v WHERE v.deleted = false AND v.inspectionExpireDate BETWEEN :startDate AND :endDate")
    List<Vehicle> findVehiclesWithInspectionExpiringSoon(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * 查询即将保险到期的车辆（30天内）
     */
    @Query("SELECT v FROM Vehicle v WHERE v.deleted = false AND v.insuranceExpireDate BETWEEN :startDate AND :endDate")
    List<Vehicle> findVehiclesWithInsuranceExpiringSoon(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * 查询年检已过期的车辆
     */
    @Query("SELECT v FROM Vehicle v WHERE v.deleted = false AND v.inspectionExpireDate < :currentDate")
    List<Vehicle> findVehiclesWithExpiredInspection(@Param("currentDate") LocalDate currentDate);
    
    /**
     * 查询保险已过期的车辆
     */
    @Query("SELECT v FROM Vehicle v WHERE v.deleted = false AND v.insuranceExpireDate < :currentDate")
    List<Vehicle> findVehiclesWithExpiredInsurance(@Param("currentDate") LocalDate currentDate);
    
    /**
     * 根据驾驶员姓名模糊查询车辆
     */
    List<Vehicle> findByDriverNameContainingAndDeletedFalseOrderByCreatedAtDesc(String driverName);
    
    /**
     * 根据品牌查询车辆
     */
    List<Vehicle> findByBrandAndDeletedFalseOrderByCreatedAtDesc(String brand);
    
    /**
     * 统计车辆总数
     */
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.deleted = false")
    long countByDeletedFalse();
    
    /**
     * 根据状态统计车辆数量
     */
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.status = :status AND v.deleted = false")
    long countByStatusAndDeletedFalse(@Param("status") Integer status);
    
    /**
     * 根据车辆类型统计数量
     */
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.vehicleType = :vehicleType AND v.deleted = false")
    long countByVehicleTypeAndDeletedFalse(@Param("vehicleType") Integer vehicleType);
    
    /**
     * 检查车辆编号是否存在
     */
    boolean existsByVehicleNoAndDeletedFalse(String vehicleNo);
    
    /**
     * 检查车牌号是否存在
     */
    boolean existsByLicensePlateAndDeletedFalse(String licensePlate);
    
    /**
     * 检查驾驶员是否已分配车辆
     */
    boolean existsByDriverIdAndDeletedFalse(Long driverId);
}
