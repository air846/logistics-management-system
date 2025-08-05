package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_order_item", indexes = {
    @Index(name = "idx_order_id", columnList = "order_id"),
    @Index(name = "idx_sku", columnList = "sku")
})
public class OrderItem extends BaseEntity {
    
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
     * 商品SKU
     */
    @NotBlank(message = "商品SKU不能为空")
    @Column(name = "sku", nullable = false, length = 100)
    private String sku;
    
    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;
    
    /**
     * 商品规格
     */
    @Column(name = "specification", length = 200)
    private String specification;
    
    /**
     * 数量
     */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit = "件";
    
    /**
     * 单件重量(kg)
     */
    @DecimalMin(value = "0.00", message = "重量不能为负数")
    @Column(name = "unit_weight", precision = 10, scale = 3)
    private BigDecimal unitWeight;
    
    /**
     * 单件体积(m³)
     */
    @DecimalMin(value = "0.00", message = "体积不能为负数")
    @Column(name = "unit_volume", precision = 10, scale = 3)
    private BigDecimal unitVolume;
    
    /**
     * 总重量(kg)
     */
    @DecimalMin(value = "0.00", message = "总重量不能为负数")
    @Column(name = "total_weight", precision = 10, scale = 3)
    private BigDecimal totalWeight;
    
    /**
     * 总体积(m³)
     */
    @DecimalMin(value = "0.00", message = "总体积不能为负数")
    @Column(name = "total_volume", precision = 10, scale = 3)
    private BigDecimal totalVolume;
    
    /**
     * 单价
     */
    @DecimalMin(value = "0.00", message = "单价不能为负数")
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    /**
     * 总价
     */
    @DecimalMin(value = "0.00", message = "总价不能为负数")
    @Column(name = "total_price", precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 255)
    private String remark;
    
    /**
     * 计算总重量
     */
    public void calculateTotalWeight() {
        if (unitWeight != null && quantity != null) {
            this.totalWeight = unitWeight.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    /**
     * 计算总体积
     */
    public void calculateTotalVolume() {
        if (unitVolume != null && quantity != null) {
            this.totalVolume = unitVolume.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    /**
     * 计算总价
     */
    public void calculateTotalPrice() {
        if (unitPrice != null && quantity != null) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
