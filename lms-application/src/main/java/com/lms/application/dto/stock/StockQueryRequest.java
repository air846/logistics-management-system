package com.lms.application.dto.stock;

import lombok.Data;

/**
 * 库存查询请求DTO
 */
@Data
public class StockQueryRequest {
    
    /**
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 每页大小
     */
    private Integer size = 10;
    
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
     * 商品分类
     */
    private String productCategory;
    
    /**
     * 库存状态
     */
    private Integer status;
    
    /**
     * 库位号
     */
    private String locationCode;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 供应商名称
     */
    private String supplierName;
    
    /**
     * 批次号
     */
    private String batchNo;
    
    /**
     * 最小库存数量
     */
    private String minQuantity;
    
    /**
     * 最大库存数量
     */
    private String maxQuantity;
    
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
     * 排序字段
     */
    private String sortField = "createdAt";
    
    /**
     * 排序方向
     */
    private String sortDirection = "desc";
}
