package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 费用结算单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_expense_settlement", indexes = {
    @Index(name = "idx_settlement_no", columnList = "settlement_no", unique = true),
    @Index(name = "idx_order_id", columnList = "order_id"),
    @Index(name = "idx_order_no", columnList = "order_no"),
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_settlement_type", columnList = "settlement_type"),
    @Index(name = "idx_settlement_status", columnList = "settlement_status"),
    @Index(name = "idx_settlement_date", columnList = "settlement_date")
})
public class ExpenseSettlement extends BaseEntity {
    
    /**
     * 结算单号
     */
    @NotBlank(message = "结算单号不能为空")
    @Column(name = "settlement_no", nullable = false, unique = true, length = 32)
    private String settlementNo;
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    @Column(name = "order_no", nullable = false, length = 32)
    private String orderNo;
    
    /**
     * 客户ID
     */
    @Column(name = "customer_id")
    private Long customerId;
    
    /**
     * 客户名称
     */
    @Column(name = "customer_name", length = 100)
    private String customerName;
    
    /**
     * 结算类型
     */
    @NotNull(message = "结算类型不能为空")
    @Column(name = "settlement_type", nullable = false)
    private Integer settlementType;
    
    /**
     * 结算状态
     */
    @NotNull(message = "结算状态不能为空")
    @Column(name = "settlement_status", nullable = false)
    private Integer settlementStatus;
    
    /**
     * 总金额
     */
    @NotNull(message = "总金额不能为空")
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;
    
    /**
     * 已结算金额
     */
    @NotNull(message = "已结算金额不能为空")
    @Column(name = "settled_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal settledAmount;
    
    /**
     * 剩余金额
     */
    @NotNull(message = "剩余金额不能为空")
    @Column(name = "remaining_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal remainingAmount;
    
    /**
     * 结算日期
     */
    @Column(name = "settlement_date")
    private LocalDate settlementDate;
    
    /**
     * 到期日期
     */
    @Column(name = "due_date")
    private LocalDate dueDate;
    
    /**
     * 币种
     */
    @Column(name = "currency", length = 10)
    private String currency;
    
    /**
     * 汇率
     */
    @Column(name = "exchange_rate", precision = 10, scale = 4)
    private BigDecimal exchangeRate;
    
    /**
     * 税率
     */
    @Column(name = "tax_rate", precision = 5, scale = 4)
    private BigDecimal taxRate;
    
    /**
     * 税额
     */
    @Column(name = "tax_amount", precision = 12, scale = 2)
    private BigDecimal taxAmount;
    
    /**
     * 折扣金额
     */
    @Column(name = "discount_amount", precision = 12, scale = 2)
    private BigDecimal discountAmount;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 结算类型枚举
     */
    public enum SettlementType {
        RECEIVABLE(1, "应收"),
        PAYABLE(2, "应付");
        
        private final Integer code;
        private final String desc;
        
        SettlementType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (SettlementType type : values()) {
                if (type.code.equals(code)) {
                    return type.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 结算状态枚举
     */
    public enum SettlementStatus {
        PENDING(1, "待结算"),
        PARTIAL(2, "部分结算"),
        COMPLETED(3, "已结算"),
        CANCELLED(4, "已取消");
        
        private final Integer code;
        private final String desc;
        
        SettlementStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (SettlementStatus status : values()) {
                if (status.code.equals(code)) {
                    return status.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 检查是否已完全结算
     */
    public boolean isFullySettled() {
        return SettlementStatus.COMPLETED.getCode().equals(this.settlementStatus);
    }
    
    /**
     * 检查是否逾期
     */
    public boolean isOverdue() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && !isFullySettled();
    }
}
