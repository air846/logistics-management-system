package com.lms.application.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单创建请求DTO
 */
@Data
public class OrderCreateRequest {
    
    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    /**
     * 客户名称
     */
    @NotBlank(message = "客户名称不能为空")
    private String customerName;
    
    /**
     * 客户电话
     */
    @NotBlank(message = "客户电话不能为空")
    private String customerPhone;
    
    /**
     * 起始地址
     */
    @NotBlank(message = "起始地址不能为空")
    private String sourceAddress;
    
    /**
     * 起始联系人
     */
    @NotBlank(message = "起始联系人不能为空")
    private String sourceContact;
    
    /**
     * 起始联系电话
     */
    @NotBlank(message = "起始联系电话不能为空")
    private String sourcePhone;
    
    /**
     * 目的地址
     */
    @NotBlank(message = "目的地址不能为空")
    private String destinationAddress;
    
    /**
     * 目的联系人
     */
    @NotBlank(message = "目的联系人不能为空")
    private String destinationContact;
    
    /**
     * 目的联系电话
     */
    @NotBlank(message = "目的联系电话不能为空")
    private String destinationPhone;
    
    /**
     * 预估费用
     */
    @Positive(message = "预估费用必须大于0")
    private BigDecimal estimatedFee;
    
    /**
     * 总重量
     */
    @Positive(message = "总重量必须大于0")
    private BigDecimal totalWeight;
    
    /**
     * 总体积
     */
    @Positive(message = "总体积必须大于0")
    private BigDecimal totalVolume;
    
    /**
     * 要求送达时间
     */
    private LocalDateTime requiredDeliveryTime;
    
    /**
     * 备注
     */
    private String remarks;
}
