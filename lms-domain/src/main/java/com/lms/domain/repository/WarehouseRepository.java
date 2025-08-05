package com.lms.domain.repository;

import com.lms.domain.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 仓库仓储接口
 */
@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long>, JpaSpecificationExecutor<Warehouse> {
    
    /**
     * 根据ID查询未删除的仓库
     */
    Optional<Warehouse> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据仓库编码查询仓库
     */
    Optional<Warehouse> findByCodeAndDeletedFalse(String code);
    
    /**
     * 根据仓库名称查询仓库
     */
    Optional<Warehouse> findByNameAndDeletedFalse(String name);
    
    /**
     * 根据状态查询仓库列表
     */
    List<Warehouse> findByStatusAndDeletedFalseOrderByCreatedAtDesc(Integer status);
    
    /**
     * 根据类型查询仓库列表
     */
    List<Warehouse> findByTypeAndDeletedFalseOrderByCreatedAtDesc(Integer type);
    
    /**
     * 根据管理员ID查询仓库列表
     */
    List<Warehouse> findByManagerIdAndDeletedFalseOrderByCreatedAtDesc(Long managerId);
    
    /**
     * 查询所有启用的仓库
     */
    @Query("SELECT w FROM Warehouse w WHERE w.status = 1 AND w.deleted = false ORDER BY w.createdAt DESC")
    List<Warehouse> findAllActiveWarehouses();
    
    /**
     * 统计仓库数量
     */
    @Query("SELECT COUNT(w) FROM Warehouse w WHERE w.deleted = false")
    long countByDeletedFalse();
    
    /**
     * 根据状态统计仓库数量
     */
    @Query("SELECT COUNT(w) FROM Warehouse w WHERE w.status = :status AND w.deleted = false")
    long countByStatusAndDeletedFalse(@Param("status") Integer status);
    
    /**
     * 查询容量使用率高的仓库
     */
    @Query("SELECT w FROM Warehouse w WHERE w.deleted = false AND w.capacity > 0 AND (w.usedCapacity / w.capacity) >= :usageRate ORDER BY (w.usedCapacity / w.capacity) DESC")
    List<Warehouse> findWarehousesWithHighUsage(@Param("usageRate") BigDecimal usageRate);
    
    /**
     * 查询可用容量大于指定值的仓库
     */
    @Query("SELECT w FROM Warehouse w WHERE w.deleted = false AND w.status = 1 AND (w.capacity - w.usedCapacity) >= :requiredCapacity ORDER BY (w.capacity - w.usedCapacity) DESC")
    List<Warehouse> findWarehousesWithAvailableCapacity(@Param("requiredCapacity") BigDecimal requiredCapacity);
    
    /**
     * 查询指定区域内的仓库
     */
    @Query("SELECT w FROM Warehouse w WHERE w.deleted = false AND w.latitude BETWEEN :minLat AND :maxLat AND w.longitude BETWEEN :minLng AND :maxLng")
    List<Warehouse> findWarehousesInArea(@Param("minLat") BigDecimal minLat, @Param("maxLat") BigDecimal maxLat, 
                                        @Param("minLng") BigDecimal minLng, @Param("maxLng") BigDecimal maxLng);
    
    /**
     * 统计总容量
     */
    @Query("SELECT COALESCE(SUM(w.capacity), 0) FROM Warehouse w WHERE w.deleted = false AND w.status = 1")
    BigDecimal getTotalCapacity();
    
    /**
     * 统计已用容量
     */
    @Query("SELECT COALESCE(SUM(w.usedCapacity), 0) FROM Warehouse w WHERE w.deleted = false AND w.status = 1")
    BigDecimal getTotalUsedCapacity();
    
    /**
     * 检查仓库编码是否存在
     */
    boolean existsByCodeAndDeletedFalse(String code);
    
    /**
     * 检查仓库名称是否存在
     */
    boolean existsByNameAndDeletedFalse(String name);
}
