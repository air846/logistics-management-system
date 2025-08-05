package com.lms.domain.repository;

import com.lms.domain.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 库存仓储接口
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long>, JpaSpecificationExecutor<Stock> {
    
    /**
     * 根据ID查询未删除的库存
     */
    Optional<Stock> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据仓库ID和SKU查询库存
     */
    Optional<Stock> findByWarehouseIdAndSkuAndDeletedFalse(Long warehouseId, String sku);
    
    /**
     * 根据仓库ID查询库存列表
     */
    List<Stock> findByWarehouseIdAndDeletedFalseOrderByCreatedAtDesc(Long warehouseId);
    
    /**
     * 根据SKU查询库存列表
     */
    List<Stock> findBySkuAndDeletedFalseOrderByCreatedAtDesc(String sku);
    
    /**
     * 根据商品名称模糊查询库存列表
     */
    List<Stock> findByProductNameContainingAndDeletedFalseOrderByCreatedAtDesc(String productName);
    
    /**
     * 根据状态查询库存列表
     */
    List<Stock> findByStatusAndDeletedFalseOrderByCreatedAtDesc(Integer status);
    
    /**
     * 查询低库存商品
     */
    @Query("SELECT s FROM Stock s WHERE s.deleted = false AND s.totalQuantity <= s.safetyStock")
    List<Stock> findLowStockItems();
    
    /**
     * 查询指定仓库的低库存商品
     */
    @Query("SELECT s FROM Stock s WHERE s.warehouseId = :warehouseId AND s.deleted = false AND s.totalQuantity <= s.safetyStock")
    List<Stock> findLowStockItemsByWarehouse(@Param("warehouseId") Long warehouseId);
    
    /**
     * 查询零库存商品
     */
    @Query("SELECT s FROM Stock s WHERE s.deleted = false AND s.totalQuantity = 0")
    List<Stock> findZeroStockItems();
    
    /**
     * 查询指定仓库的零库存商品
     */
    @Query("SELECT s FROM Stock s WHERE s.warehouseId = :warehouseId AND s.deleted = false AND s.totalQuantity = 0")
    List<Stock> findZeroStockItemsByWarehouse(@Param("warehouseId") Long warehouseId);
    
    /**
     * 查询库存充足的商品
     */
    @Query("SELECT s FROM Stock s WHERE s.deleted = false AND s.availableQuantity >= :requiredQuantity")
    List<Stock> findStocksWithSufficientQuantity(@Param("requiredQuantity") Integer requiredQuantity);
    
    /**
     * 根据仓库ID和商品名称查询库存
     */
    @Query("SELECT s FROM Stock s WHERE s.warehouseId = :warehouseId AND s.productName LIKE %:productName% AND s.deleted = false")
    List<Stock> findByWarehouseIdAndProductNameContaining(@Param("warehouseId") Long warehouseId, @Param("productName") String productName);
    
    /**
     * 统计库存总数
     */
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.deleted = false")
    long countByDeletedFalse();
    
    /**
     * 统计指定仓库的库存总数
     */
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.warehouseId = :warehouseId AND s.deleted = false")
    long countByWarehouseIdAndDeletedFalse(@Param("warehouseId") Long warehouseId);
    
    /**
     * 统计低库存商品数量
     */
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.deleted = false AND s.totalQuantity <= s.safetyStock")
    long countLowStockItems();
    
    /**
     * 统计零库存商品数量
     */
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.deleted = false AND s.totalQuantity = 0")
    long countZeroStockItems();
    
    /**
     * 统计总库存数量
     */
    @Query("SELECT COALESCE(SUM(s.totalQuantity), 0) FROM Stock s WHERE s.deleted = false")
    long getTotalStockQuantity();
    
    /**
     * 统计可用库存数量
     */
    @Query("SELECT COALESCE(SUM(s.availableQuantity), 0) FROM Stock s WHERE s.deleted = false")
    long getTotalAvailableQuantity();
    
    /**
     * 统计预留库存数量
     */
    @Query("SELECT COALESCE(SUM(s.reservedQuantity), 0) FROM Stock s WHERE s.deleted = false")
    long getTotalReservedQuantity();
    
    /**
     * 检查仓库和SKU组合是否存在
     */
    boolean existsByWarehouseIdAndSkuAndDeletedFalse(Long warehouseId, String sku);
    
    /**
     * 根据库位号查询库存
     */
    List<Stock> findByLocationCodeAndDeletedFalseOrderByCreatedAtDesc(String locationCode);
}
