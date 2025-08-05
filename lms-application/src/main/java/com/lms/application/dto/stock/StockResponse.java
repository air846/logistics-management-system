package com.lms.application.dto.stock;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存响应DTO
 */
@Data
@Builder
public class StockResponse {
    
    /**
     * 库存ID
     */
    private Long id;
    
    /**
     * 仓库ID
     */
    private Long warehouseId;
    
    /**
     * 仓库名称
     */
    private String warehouseName;
    
    /**
     * SKU
     */
    private String sku;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品规格
     */
    private String productSpec;
    
    /**
     * 商品单位
     */
    private String productUnit;
    
    /**
     * 商品分类
     */
    private String productCategory;
    
    /**
     * 总库存数量
     */
    private Integer totalQuantity;
    
    /**
     * 可用库存数量
     */
    private Integer availableQuantity;
    
    /**
     * 预留库存数量
     */
    private Integer reservedQuantity;
    
    /**
     * 安全库存数量
     */
    private Integer safetyStock;
    
    /**
     * 最大库存数量
     */
    private Integer maxStock;
    
    /**
     * 最小库存数量
     */
    private Integer minStock;
    
    /**
     * 单位重量(kg)
     */
    private BigDecimal unitWeight;
    
    /**
     * 单位体积(m³)
     */
    private BigDecimal unitVolume;
    
    /**
     * 单位成本
     */
    private BigDecimal unitCost;
    
    /**
     * 总重量
     */
    private BigDecimal totalWeight;
    
    /**
     * 总体积
     */
    private BigDecimal totalVolume;
    
    /**
     * 总价值
     */
    private BigDecimal totalValue;
    
    /**
     * 库存状态
     */
    private Integer status;
    
    /**
     * 库存状态名称
     */
    private String statusName;
    
    /**
     * 库位号
     */
    private String locationCode;
    
    /**
     * 生产日期
     */
    private LocalDateTime productionDate;
    
    /**
     * 过期日期
     */
    private LocalDateTime expiryDate;
    
    /**
     * 批次号
     */
    private String batchNo;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 供应商名称
     */
    private String supplierName;
    
    /**
     * 最后入库时间
     */
    private LocalDateTime lastInTime;
    
    /**
     * 最后出库时间
     */
    private LocalDateTime lastOutTime;
    
    /**
     * 是否低库存
     */
    private Boolean isLowStock;
    
    /**
     * 是否零库存
     */
    private Boolean isZeroStock;
    
    /**
     * 是否即将过期
     */
    private Boolean isNearExpiry;
    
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
