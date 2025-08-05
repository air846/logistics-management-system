package com.lms.domain.repository;

import com.lms.domain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 订单仓储接口
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    
    /**
     * 根据ID查询未删除的订单
     */
    Optional<Order> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据订单号查询订单
     */
    Optional<Order> findByOrderNoAndDeletedFalse(String orderNo);
    
    /**
     * 根据客户ID查询订单列表
     */
    List<Order> findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(Long customerId);
    
    /**
     * 根据状态查询订单列表
     */
    List<Order> findByStatusAndDeletedFalseOrderByCreatedAtDesc(Integer status);
    
    /**
     * 查询指定时间范围内的订单
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startTime AND o.createdAt <= :endTime AND o.deleted = false ORDER BY o.createdAt DESC")
    List<Order> findByCreatedAtBetweenAndDeletedFalse(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计订单数量
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.deleted = false")
    long countByDeletedFalse();
    
    /**
     * 根据状态统计订单数量
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status AND o.deleted = false")
    long countByStatusAndDeletedFalse(@Param("status") Integer status);
    
    /**
     * 查询今日订单数量
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE DATE(o.createdAt) = DATE(CURRENT_TIMESTAMP) AND o.deleted = false")
    long countTodayOrders();
    
    /**
     * 查询本月订单数量
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE YEAR(o.createdAt) = YEAR(CURRENT_DATE) AND MONTH(o.createdAt) = MONTH(CURRENT_DATE) AND o.deleted = false")
    long countThisMonthOrders();
}
