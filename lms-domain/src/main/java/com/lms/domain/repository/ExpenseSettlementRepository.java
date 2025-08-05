package com.lms.domain.repository;

import com.lms.domain.entity.ExpenseSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 费用结算单仓储接口
 */
@Repository
public interface ExpenseSettlementRepository extends JpaRepository<ExpenseSettlement, Long>, JpaSpecificationExecutor<ExpenseSettlement> {
    
    /**
     * 根据ID查询未删除的结算单
     */
    Optional<ExpenseSettlement> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据结算单号查询结算单
     */
    Optional<ExpenseSettlement> findBySettlementNoAndDeletedFalse(String settlementNo);
    
    /**
     * 根据订单ID查询结算单
     */
    List<ExpenseSettlement> findByOrderIdAndDeletedFalseOrderByCreatedAtDesc(Long orderId);
    
    /**
     * 根据订单号查询结算单
     */
    List<ExpenseSettlement> findByOrderNoAndDeletedFalseOrderByCreatedAtDesc(String orderNo);
    
    /**
     * 根据客户ID查询结算单
     */
    List<ExpenseSettlement> findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(Long customerId);
    
    /**
     * 根据结算类型查询结算单
     */
    List<ExpenseSettlement> findBySettlementTypeAndDeletedFalseOrderByCreatedAtDesc(Integer settlementType);
    
    /**
     * 根据结算状态查询结算单
     */
    List<ExpenseSettlement> findBySettlementStatusAndDeletedFalseOrderByCreatedAtDesc(Integer settlementStatus);
    
    /**
     * 查询待结算的单据
     */
    @Query("SELECT es FROM ExpenseSettlement es WHERE es.settlementStatus = 1 AND es.deleted = false ORDER BY es.createdAt DESC")
    List<ExpenseSettlement> findPendingSettlements();
    
    /**
     * 查询逾期未结算的单据
     */
    @Query("SELECT es FROM ExpenseSettlement es WHERE es.dueDate < :currentDate AND es.settlementStatus IN (1, 2) AND es.deleted = false ORDER BY es.dueDate ASC")
    List<ExpenseSettlement> findOverdueSettlements(@Param("currentDate") LocalDate currentDate);
    
    /**
     * 根据日期范围查询结算单
     */
    @Query("SELECT es FROM ExpenseSettlement es WHERE es.settlementDate BETWEEN :startDate AND :endDate AND es.deleted = false ORDER BY es.settlementDate DESC")
    List<ExpenseSettlement> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * 统计结算单总数
     */
    @Query("SELECT COUNT(es) FROM ExpenseSettlement es WHERE es.deleted = false")
    long countByDeletedFalse();
    
    /**
     * 根据结算类型统计数量
     */
    @Query("SELECT COUNT(es) FROM ExpenseSettlement es WHERE es.settlementType = :settlementType AND es.deleted = false")
    long countBySettlementTypeAndDeletedFalse(@Param("settlementType") Integer settlementType);
    
    /**
     * 根据结算状态统计数量
     */
    @Query("SELECT COUNT(es) FROM ExpenseSettlement es WHERE es.settlementStatus = :settlementStatus AND es.deleted = false")
    long countBySettlementStatusAndDeletedFalse(@Param("settlementStatus") Integer settlementStatus);
    
    /**
     * 统计应收总金额
     */
    @Query("SELECT COALESCE(SUM(es.totalAmount), 0) FROM ExpenseSettlement es WHERE es.settlementType = 1 AND es.deleted = false")
    BigDecimal sumReceivableAmount();
    
    /**
     * 统计应付总金额
     */
    @Query("SELECT COALESCE(SUM(es.totalAmount), 0) FROM ExpenseSettlement es WHERE es.settlementType = 2 AND es.deleted = false")
    BigDecimal sumPayableAmount();
    
    /**
     * 统计已收款总金额
     */
    @Query("SELECT COALESCE(SUM(es.settledAmount), 0) FROM ExpenseSettlement es WHERE es.settlementType = 1 AND es.deleted = false")
    BigDecimal sumReceivedAmount();
    
    /**
     * 统计已付款总金额
     */
    @Query("SELECT COALESCE(SUM(es.settledAmount), 0) FROM ExpenseSettlement es WHERE es.settlementType = 2 AND es.deleted = false")
    BigDecimal sumPaidAmount();
    
    /**
     * 检查结算单号是否存在
     */
    boolean existsBySettlementNoAndDeletedFalse(String settlementNo);
    
    /**
     * 检查订单是否已有结算单
     */
    boolean existsByOrderIdAndDeletedFalse(Long orderId);
}
