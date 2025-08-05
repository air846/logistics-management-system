package com.lms.application.dto.order;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应DTO
 */
@Data
@Builder
public class OrderResponse {
    
    /**
     * 订单ID
     */
    private Long id;
    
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
     * 客户电话
     */
    private String customerPhone;
    
    /**
     * 起始地址
     */
    private String sourceAddress;
    
    /**
     * 起始联系人
     */
    private String sourceContact;
    
    /**
     * 起始联系电话
     */
    private String sourcePhone;
    
    /**
     * 目的地址
     */
    private String destinationAddress;
    
    /**
     * 目的联系人
     */
    private String destinationContact;
    
    /**
     * 目的联系电话
     */
    private String destinationPhone;
    
    /**
     * 订单状态
     */
    private Integer status;
    
    /**
     * 订单状态名称
     */
    private String statusName;
    
    /**
     * 预估费用
     */
    private BigDecimal estimatedFee;
    
    /**
     * 总重量
     */
    private BigDecimal totalWeight;
    
    /**
     * 总体积
     */
    private BigDecimal totalVolume;
    
    /**
     * 要求送达时间
     */
    private LocalDateTime requiredDeliveryTime;
    
    /**
     * 备注
     */
    private String remarks;
    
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
