package com.lms.application.dto.finance;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用结算响应
 */
@Data
@Builder
public class FinanceResponse {
    
    /**
     * 结算单ID
     */
    private Long id;
    
    /**
     * 结算单号
     */
    private String settlementNo;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 客户ID
     */
    private Long customerId;
    
    /**
     * 客户名称
     */
    private String customerName;
    
    /**
     * 结算类型
     */
    private Integer settlementType;
    
    /**
     * 结算类型名称
     */
    private String settlementTypeName;
    
    /**
     * 结算状态
     */
    private Integer settlementStatus;
    
    /**
     * 结算状态名称
     */
    private String settlementStatusName;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 已结算金额
     */
    private BigDecimal settledAmount;
    
    /**
     * 剩余金额
     */
    private BigDecimal remainingAmount;
    
    /**
     * 结算日期
     */
    private LocalDate settlementDate;
    
    /**
     * 到期日期
     */
    private LocalDate dueDate;
    
    /**
     * 币种
     */
    private String currency;
    
    /**
     * 汇率
     */
    private BigDecimal exchangeRate;
    
    /**
     * 税率
     */
    private BigDecimal taxRate;
    
    /**
     * 税额
     */
    private BigDecimal taxAmount;
    
    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;
    
    /**
     * 是否逾期
     */
    private Boolean isOverdue;
    
    /**
     * 逾期天数
     */
    private Integer overdueDays;
    
    /**
     * 结算进度百分比
     */
    private Integer progressPercentage;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 版本号
     */
    private Long version;
}
