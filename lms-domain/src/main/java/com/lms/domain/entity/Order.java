package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_order", indexes = {
    @Index(name = "idx_order_no", columnList = "order_no", unique = true),
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class Order extends BaseEntity {
    
    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;
    
    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空")
    @Column(name = "customer_id", nullable = false)
    private Long customerId;
    
    /**
     * 客户名称
     */
    @Column(name = "customer_name", length = 100)
    private String customerName;
    
    /**
     * 客户联系电话
     */
    @Column(name = "customer_phone", length = 20)
    private String customerPhone;
    
    /**
     * 发货地址
     */
    @NotBlank(message = "发货地址不能为空")
    @Column(name = "source_address", nullable = false, length = 500)
    private String sourceAddress;
    
    /**
     * 发货联系人
     */
    @Column(name = "source_contact", length = 50)
    private String sourceContact;
    
    /**
     * 发货联系电话
     */
    @Column(name = "source_phone", length = 20)
    private String sourcePhone;
    
    /**
     * 收货地址
     */
    @NotBlank(message = "收货地址不能为空")
    @Column(name = "destination_address", nullable = false, length = 500)
    private String destinationAddress;
    
    /**
     * 收货联系人
     */
    @Column(name = "destination_contact", length = 50)
    private String destinationContact;
    
    /**
     * 收货联系电话
     */
    @Column(name = "destination_phone", length = 20)
    private String destinationPhone;
    
    /**
     * 订单状态
     */
    @NotNull(message = "订单状态不能为空")
    @Column(name = "status", nullable = false)
    private Integer status;
    
    /**
     * 预估费用
     */
    @DecimalMin(value = "0.00", message = "预估费用不能为负数")
    @Column(name = "estimated_fee", precision = 10, scale = 2)
    private BigDecimal estimatedFee;
    
    /**
     * 实际费用
     */
    @DecimalMin(value = "0.00", message = "实际费用不能为负数")
    @Column(name = "actual_fee", precision = 10, scale = 2)
    private BigDecimal actualFee;
    
    /**
     * 总重量(kg)
     */
    @DecimalMin(value = "0.00", message = "重量不能为负数")
    @Column(name = "total_weight", precision = 10, scale = 3)
    private BigDecimal totalWeight;
    
    /**
     * 总体积(m³)
     */
    @DecimalMin(value = "0.00", message = "体积不能为负数")
    @Column(name = "total_volume", precision = 10, scale = 3)
    private BigDecimal totalVolume;
    
    /**
     * 要求送达时间
     */
    @Column(name = "required_delivery_time")
    private LocalDateTime requiredDeliveryTime;
    
    /**
     * 实际送达时间
     */
    @Column(name = "actual_delivery_time")
    private LocalDateTime actualDeliveryTime;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 订单明细
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;
    
    /**
     * 订单状态枚举
     */
    public enum Status {
        PENDING(1, "待处理"),
        CONFIRMED(2, "已确认"),
        ALLOCATED(3, "已分配"),
        IN_TRANSIT(4, "运输中"),
        DELIVERED(5, "已送达"),
        COMPLETED(6, "已完成"),
        CANCELLED(9, "已取消");
        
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

        /**
         * 根据状态码获取状态名称
         */
        public static String getNameByCode(Integer code) {
            if (code == null) {
                return "未知";
            }
            for (Status status : values()) {
                if (status.code.equals(code)) {
                    return status.desc;
                }
            }
            return "未知";
        }
    }
}
