package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发票实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_invoice", indexes = {
    @Index(name = "idx_invoice_no", columnList = "invoice_no", unique = true),
    @Index(name = "idx_order_id", columnList = "order_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_issue_date", columnList = "issue_date")
})
public class Invoice extends BaseEntity {
    
    /**
     * 发票号
     */
    @NotBlank(message = "发票号不能为空")
    @Column(name = "invoice_no", nullable = false, unique = true, length = 32)
    private String invoiceNo;
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    /**
     * 订单关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    private Order order;
    
    /**
     * 发票类型：1-运费发票，2-代收货款发票，3-其他费用发票
     */
    @NotNull(message = "发票类型不能为空")
    @Column(name = "type", nullable = false)
    private Integer type;
    
    /**
     * 发票金额
     */
    @NotNull(message = "发票金额不能为空")
    @DecimalMin(value = "0.00", message = "发票金额不能为负数")
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    /**
     * 税率
     */
    @DecimalMin(value = "0.00", message = "税率不能为负数")
    @Column(name = "tax_rate", precision = 5, scale = 4)
    private BigDecimal taxRate;
    
    /**
     * 税额
     */
    @DecimalMin(value = "0.00", message = "税额不能为负数")
    @Column(name = "tax_amount", precision = 10, scale = 2)
    private BigDecimal taxAmount;
    
    /**
     * 不含税金额
     */
    @DecimalMin(value = "0.00", message = "不含税金额不能为负数")
    @Column(name = "amount_without_tax", precision = 10, scale = 2)
    private BigDecimal amountWithoutTax;
    
    /**
     * 开票日期
     */
    @Column(name = "issue_date")
    private LocalDateTime issueDate;
    
    /**
     * 付款日期
     */
    @Column(name = "payment_date")
    private LocalDateTime paymentDate;
    
    /**
     * 发票状态：1-待开票，2-已开票，3-已付款，4-已作废
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 付款方式：1-现金，2-银行转账，3-支票，4-在线支付
     */
    @Column(name = "payment_method")
    private Integer paymentMethod;
    
    /**
     * 开票公司
     */
    @Column(name = "issuer_company", length = 200)
    private String issuerCompany;
    
    /**
     * 收票公司
     */
    @Column(name = "recipient_company", length = 200)
    private String recipientCompany;
    
    /**
     * 收票公司税号
     */
    @Column(name = "recipient_tax_no", length = 50)
    private String recipientTaxNo;
    
    /**
     * 收票公司地址
     */
    @Column(name = "recipient_address", length = 500)
    private String recipientAddress;
    
    /**
     * 收票公司电话
     */
    @Column(name = "recipient_phone", length = 50)
    private String recipientPhone;
    
    /**
     * 收票公司开户行
     */
    @Column(name = "recipient_bank", length = 200)
    private String recipientBank;
    
    /**
     * 收票公司银行账号
     */
    @Column(name = "recipient_account", length = 50)
    private String recipientAccount;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 发票类型枚举
     */
    public enum Type {
        FREIGHT(1, "运费发票"),
        COD(2, "代收货款发票"),
        OTHER(3, "其他费用发票");
        
        private final Integer code;
        private final String desc;
        
        Type(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
    
    /**
     * 发票状态枚举
     */
    public enum Status {
        PENDING(1, "待开票"),
        ISSUED(2, "已开票"),
        PAID(3, "已付款"),
        CANCELLED(4, "已作废");
        
        private final Integer code;
        private final String desc;
        
        Status(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
    
    /**
     * 付款方式枚举
     */
    public enum PaymentMethod {
        CASH(1, "现金"),
        BANK_TRANSFER(2, "银行转账"),
        CHECK(3, "支票"),
        ONLINE_PAYMENT(4, "在线支付");
        
        private final Integer code;
        private final String desc;
        
        PaymentMethod(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
    
    /**
     * 开具发票
     */
    public void issueInvoice() {
        if (!Status.PENDING.getCode().equals(this.status)) {
            throw new IllegalStateException("只有待开票状态的发票才能开具");
        }
        this.status = Status.ISSUED.getCode();
        this.issueDate = LocalDateTime.now();
    }
    
    /**
     * 确认付款
     */
    public void confirmPayment(Integer paymentMethod) {
        if (!Status.ISSUED.getCode().equals(this.status)) {
            throw new IllegalStateException("只有已开票状态的发票才能确认付款");
        }
        this.status = Status.PAID.getCode();
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDateTime.now();
    }
    
    /**
     * 作废发票
     */
    public void cancelInvoice() {
        if (Status.PAID.getCode().equals(this.status)) {
            throw new IllegalStateException("已付款的发票不能作废");
        }
        this.status = Status.CANCELLED.getCode();
    }
    
    /**
     * 计算税额和不含税金额
     */
    public void calculateTax() {
        if (amount != null && taxRate != null) {
            // 税额 = 含税金额 / (1 + 税率) * 税率
            BigDecimal divisor = BigDecimal.ONE.add(taxRate);
            this.amountWithoutTax = amount.divide(divisor, 2, java.math.RoundingMode.HALF_UP);
            this.taxAmount = amount.subtract(amountWithoutTax);
        }
    }
}
