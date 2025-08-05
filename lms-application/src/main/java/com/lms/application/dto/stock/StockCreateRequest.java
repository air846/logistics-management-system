package com.lms.application.dto.stock;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存创建请求DTO
 */
@Data
public class StockCreateRequest {
    
    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;
    
    /**
     * SKU
     */
    @NotBlank(message = "SKU不能为空")
    private String sku;
    
    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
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
    @DecimalMin(value = "0", message = "库存数量不能为负数")
    private Integer totalQuantity = 0;
    
    /**
     * 可用库存数量
     */
    @DecimalMin(value = "0", message = "可用库存数量不能为负数")
    private Integer availableQuantity = 0;
    
    /**
     * 预留库存数量
     */
    @DecimalMin(value = "0", message = "预留库存数量不能为负数")
    private Integer reservedQuantity = 0;
    
    /**
     * 安全库存数量
     */
    @DecimalMin(value = "0", message = "安全库存数量不能为负数")
    private Integer safetyStock = 0;
    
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
    @DecimalMin(value = "0", message = "单位重量不能为负数")
    private BigDecimal unitWeight;
    
    /**
     * 单位体积(m³)
     */
    @DecimalMin(value = "0", message = "单位体积不能为负数")
    private BigDecimal unitVolume;
    
    /**
     * 单位成本
     */
    @DecimalMin(value = "0", message = "单位成本不能为负数")
    private BigDecimal unitCost;
    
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
     * 备注
     */
    private String remark;
}
