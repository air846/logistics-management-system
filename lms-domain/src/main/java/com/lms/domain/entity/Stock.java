package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_stock", 
    indexes = {
        @Index(name = "idx_warehouse_sku", columnList = "warehouse_id,sku", unique = true),
        @Index(name = "idx_warehouse_id", columnList = "warehouse_id"),
        @Index(name = "idx_sku", columnList = "sku")
    }
)
public class Stock extends BaseEntity {
    
    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    
    /**
     * 仓库关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", insertable = false, updatable = false)
    private Warehouse warehouse;
    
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
     * 可用库存数量
     */
    @NotNull(message = "可用库存数量不能为空")
    @Min(value = 0, message = "可用库存数量不能为负数")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity = 0;
    
    /**
     * 预留库存数量
     */
    @NotNull(message = "预留库存数量不能为空")
    @Min(value = 0, message = "预留库存数量不能为负数")
    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity = 0;
    
    /**
     * 总库存数量
     */
    @NotNull(message = "总库存数量不能为空")
    @Min(value = 0, message = "总库存数量不能为负数")
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity = 0;
    
    /**
     * 安全库存数量
     */
    @Min(value = 0, message = "安全库存数量不能为负数")
    @Column(name = "safety_stock", nullable = false)
    private Integer safetyStock = 0;
    
    /**
     * 最大库存数量
     */
    @Min(value = 0, message = "最大库存数量不能为负数")
    @Column(name = "max_stock")
    private Integer maxStock;
    
    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit = "件";
    
    /**
     * 库位号
     */
    @Column(name = "location_code", length = 50)
    private String locationCode;
    
    /**
     * 库存状态：1-正常，2-冻结，3-损坏
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 255)
    private String remark;
    
    /**
     * 库存状态枚举
     */
    public enum Status {
        NORMAL(1, "正常"),
        FROZEN(2, "冻结"),
        DAMAGED(3, "损坏");
        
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
    
    /**
     * 检查库存是否充足
     */
    public boolean isStockSufficient(Integer requiredQuantity) {
        return availableQuantity >= requiredQuantity;
    }
    
    /**
     * 检查是否低于安全库存
     */
    public boolean isBelowSafetyStock() {
        return totalQuantity < safetyStock;
    }
    
    /**
     * 预留库存
     */
    public void reserveStock(Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("预留数量必须大于0");
        }
        if (availableQuantity < quantity) {
            throw new IllegalArgumentException("可用库存不足");
        }
        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
    }
    
    /**
     * 释放预留库存
     */
    public void releaseReservedStock(Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("释放数量必须大于0");
        }
        if (reservedQuantity < quantity) {
            throw new IllegalArgumentException("预留库存不足");
        }
        this.reservedQuantity -= quantity;
        this.availableQuantity += quantity;
    }
    
    /**
     * 出库
     */
    public void outbound(Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("出库数量必须大于0");
        }
        if (reservedQuantity < quantity) {
            throw new IllegalArgumentException("预留库存不足");
        }
        this.reservedQuantity -= quantity;
        this.totalQuantity -= quantity;
    }
    
    /**
     * 入库
     */
    public void inbound(Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("入库数量必须大于0");
        }
        this.availableQuantity += quantity;
        this.totalQuantity += quantity;
    }
}
