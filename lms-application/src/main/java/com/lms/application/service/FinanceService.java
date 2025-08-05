package com.lms.application.service;

import com.lms.application.dto.finance.FinanceQueryRequest;
import com.lms.application.dto.finance.FinanceResponse;
import com.lms.common.response.PageResponse;
import com.lms.domain.entity.ExpenseSettlement;
import com.lms.domain.repository.ExpenseSettlementRepository;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 费用结算服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceService {
    
    private final ExpenseSettlementRepository expenseSettlementRepository;
    
    /**
     * 分页查询费用结算
     */
    public PageResponse<FinanceResponse> queryFinance(FinanceQueryRequest request) {
        // 构建查询条件
        Specification<ExpenseSettlement> spec = buildSpecification(request);
        
        // 构建分页和排序
        Sort sort = buildSort(request.getSortField(), request.getSortDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        
        // 执行查询
        Page<ExpenseSettlement> page = expenseSettlementRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<FinanceResponse> responses = page.getContent().stream()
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
     * 根据ID获取费用结算详情
     */
    public Optional<FinanceResponse> getFinanceById(Long id) {
        return expenseSettlementRepository.findByIdAndDeletedFalse(id)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据结算单号获取费用结算详情
     */
    public Optional<FinanceResponse> getFinanceBySettlementNo(String settlementNo) {
        return expenseSettlementRepository.findBySettlementNoAndDeletedFalse(settlementNo)
                .map(this::convertToResponse);
    }
    
    /**
     * 获取财务统计数据
     */
    public Map<String, Object> getFinanceStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 应收应付统计
        BigDecimal totalReceivable = expenseSettlementRepository.sumReceivableAmount();
        BigDecimal totalPayable = expenseSettlementRepository.sumPayableAmount();
        BigDecimal totalReceived = expenseSettlementRepository.sumReceivedAmount();
        BigDecimal totalPaid = expenseSettlementRepository.sumPaidAmount();
        
        statistics.put("totalReceivable", totalReceivable);
        statistics.put("totalPayable", totalPayable);
        statistics.put("totalReceived", totalReceived);
        statistics.put("totalPaid", totalPaid);
        statistics.put("receivableBalance", totalReceivable.subtract(totalReceived));
        statistics.put("payableBalance", totalPayable.subtract(totalPaid));
        
        // 状态统计
        long pendingCount = expenseSettlementRepository.countBySettlementStatusAndDeletedFalse(1);
        long partialCount = expenseSettlementRepository.countBySettlementStatusAndDeletedFalse(2);
        long completedCount = expenseSettlementRepository.countBySettlementStatusAndDeletedFalse(3);
        
        statistics.put("pendingCount", pendingCount);
        statistics.put("partialCount", partialCount);
        statistics.put("completedCount", completedCount);
        
        // 逾期统计
        List<ExpenseSettlement> overdueList = expenseSettlementRepository.findOverdueSettlements(LocalDate.now());
        statistics.put("overdueCount", overdueList.size());
        
        return statistics;
    }
    
    /**
     * 获取逾期结算单
     */
    public List<FinanceResponse> getOverdueSettlements() {
        return expenseSettlementRepository.findOverdueSettlements(LocalDate.now()).stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * 构建查询条件
     */
    private Specification<ExpenseSettlement> buildSpecification(FinanceQueryRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 基础条件：未删除
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            
            // 结算单号
            if (StringUtils.hasText(request.getSettlementNo())) {
                predicates.add(criteriaBuilder.like(root.get("settlementNo"), "%" + request.getSettlementNo() + "%"));
            }
            
            // 订单号
            if (StringUtils.hasText(request.getOrderNo())) {
                predicates.add(criteriaBuilder.like(root.get("orderNo"), "%" + request.getOrderNo() + "%"));
            }
            
            // 客户名称
            if (StringUtils.hasText(request.getCustomerName())) {
                predicates.add(criteriaBuilder.like(root.get("customerName"), "%" + request.getCustomerName() + "%"));
            }
            
            // 结算类型
            if (request.getSettlementType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("settlementType"), request.getSettlementType()));
            }
            
            // 结算状态
            if (request.getSettlementStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("settlementStatus"), request.getSettlementStatus()));
            }
            
            // 日期范围
            if (StringUtils.hasText(request.getStartDate())) {
                LocalDate startDate = LocalDate.parse(request.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("settlementDate"), startDate));
            }
            
            if (StringUtils.hasText(request.getEndDate())) {
                LocalDate endDate = LocalDate.parse(request.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("settlementDate"), endDate));
            }
            
            // 金额范围
            if (StringUtils.hasText(request.getMinAmount())) {
                BigDecimal minAmount = new BigDecimal(request.getMinAmount());
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("totalAmount"), minAmount));
            }
            
            if (StringUtils.hasText(request.getMaxAmount())) {
                BigDecimal maxAmount = new BigDecimal(request.getMaxAmount());
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("totalAmount"), maxAmount));
            }
            
            // 是否逾期
            if (Boolean.TRUE.equals(request.getOverdue())) {
                predicates.add(criteriaBuilder.lessThan(root.get("dueDate"), LocalDate.now()));
                predicates.add(criteriaBuilder.in(root.get("settlementStatus")).value(List.of(1, 2)));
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
    private FinanceResponse convertToResponse(ExpenseSettlement settlement) {
        // 计算逾期天数
        Integer overdueDays = null;
        boolean isOverdue = settlement.isOverdue();
        if (isOverdue && settlement.getDueDate() != null) {
            overdueDays = (int) ChronoUnit.DAYS.between(settlement.getDueDate(), LocalDate.now());
        }
        
        // 计算结算进度百分比
        Integer progressPercentage = 0;
        if (settlement.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            progressPercentage = settlement.getSettledAmount()
                    .divide(settlement.getTotalAmount(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .intValue();
        }
        
        return FinanceResponse.builder()
                .id(settlement.getId())
                .settlementNo(settlement.getSettlementNo())
                .orderId(settlement.getOrderId())
                .orderNo(settlement.getOrderNo())
                .customerId(settlement.getCustomerId())
                .customerName(settlement.getCustomerName())
                .settlementType(settlement.getSettlementType())
                .settlementTypeName(ExpenseSettlement.SettlementType.getNameByCode(settlement.getSettlementType()))
                .settlementStatus(settlement.getSettlementStatus())
                .settlementStatusName(ExpenseSettlement.SettlementStatus.getNameByCode(settlement.getSettlementStatus()))
                .totalAmount(settlement.getTotalAmount())
                .settledAmount(settlement.getSettledAmount())
                .remainingAmount(settlement.getRemainingAmount())
                .settlementDate(settlement.getSettlementDate())
                .dueDate(settlement.getDueDate())
                .currency(settlement.getCurrency())
                .exchangeRate(settlement.getExchangeRate())
                .taxRate(settlement.getTaxRate())
                .taxAmount(settlement.getTaxAmount())
                .discountAmount(settlement.getDiscountAmount())
                .isOverdue(isOverdue)
                .overdueDays(overdueDays)
                .progressPercentage(progressPercentage)
                .remark(settlement.getRemark())
                .createdAt(settlement.getCreatedAt())
                .updatedAt(settlement.getUpdatedAt())
                .createdBy(settlement.getCreatedBy())
                .updatedBy(settlement.getUpdatedBy())
                .version(settlement.getVersion())
                .build();
    }
}
