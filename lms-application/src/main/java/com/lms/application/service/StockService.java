package com.lms.application.service;

import com.lms.application.dto.stock.*;
import com.lms.common.exception.BusinessException;
import com.lms.common.response.PageResponse;
import com.lms.domain.entity.Stock;
import com.lms.domain.entity.Warehouse;
import com.lms.domain.repository.StockRepository;
import com.lms.domain.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 库存服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {
    
    private final StockRepository stockRepository;
    private final WarehouseRepository warehouseRepository;
    
    /**
     * 分页查询库存
     */
    @Transactional(readOnly = true)
    public PageResponse<StockResponse> queryStocks(StockQueryRequest request) {
        // 构建分页参数
        Sort sort = Sort.by(
            "desc".equalsIgnoreCase(request.getSortDirection()) ? 
            Sort.Direction.DESC : Sort.Direction.ASC,
            request.getSortField()
        );
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        
        // 构建查询条件
        Specification<Stock> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 仓库ID查询
            if (request.getWarehouseId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("warehouseId"), request.getWarehouseId()));
            }
            
            // 仓库名称模糊查询
            if (StringUtils.hasText(request.getWarehouseName())) {
                predicates.add(criteriaBuilder.like(root.get("warehouseName"), "%" + request.getWarehouseName() + "%"));
            }
            
            // SKU查询
            if (StringUtils.hasText(request.getSku())) {
                predicates.add(criteriaBuilder.like(root.get("sku"), "%" + request.getSku() + "%"));
            }
            
            // 商品名称模糊查询
            if (StringUtils.hasText(request.getProductName())) {
                predicates.add(criteriaBuilder.like(root.get("productName"), "%" + request.getProductName() + "%"));
            }
            
            // 商品分类查询
            if (StringUtils.hasText(request.getProductCategory())) {
                predicates.add(criteriaBuilder.like(root.get("productCategory"), "%" + request.getProductCategory() + "%"));
            }
            
            // 库存状态查询
            if (request.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            
            // 库位号查询
            if (StringUtils.hasText(request.getLocationCode())) {
                predicates.add(criteriaBuilder.like(root.get("locationCode"), "%" + request.getLocationCode() + "%"));
            }
            
            // 供应商查询
            if (request.getSupplierId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("supplierId"), request.getSupplierId()));
            }
            if (StringUtils.hasText(request.getSupplierName())) {
                predicates.add(criteriaBuilder.like(root.get("supplierName"), "%" + request.getSupplierName() + "%"));
            }
            
            // 批次号查询
            if (StringUtils.hasText(request.getBatchNo())) {
                predicates.add(criteriaBuilder.like(root.get("batchNo"), "%" + request.getBatchNo() + "%"));
            }
            
            // 库存数量范围查询
            if (StringUtils.hasText(request.getMinQuantity())) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("totalQuantity"), Integer.valueOf(request.getMinQuantity())));
            }
            if (StringUtils.hasText(request.getMaxQuantity())) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("totalQuantity"), Integer.valueOf(request.getMaxQuantity())));
            }
            
            // 低库存查询
            if (Boolean.TRUE.equals(request.getIsLowStock())) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("totalQuantity"), root.get("safetyStock")));
            }
            
            // 零库存查询
            if (Boolean.TRUE.equals(request.getIsZeroStock())) {
                predicates.add(criteriaBuilder.equal(root.get("totalQuantity"), 0));
            }
            
            // 即将过期查询
            if (Boolean.TRUE.equals(request.getIsNearExpiry())) {
                LocalDateTime thirtyDaysLater = LocalDateTime.now().plusDays(30);
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("expiryDate"), thirtyDaysLater));
            }
            
            // 逻辑删除过滤
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        
        // 执行查询
        Page<Stock> page = stockRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<StockResponse> content = page.getContent().stream()
                .map(this::convertToResponse)
                .toList();
        
        return PageResponse.of(
                content,
                page.getTotalElements(),
                (long) request.getPage(),
                (long) request.getSize()
        );
    }
    
    /**
     * 根据ID查询库存
     */
    @Transactional(readOnly = true)
    public StockResponse getStockById(Long id) {
        Stock stock = stockRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("库存不存在"));
        return convertToResponse(stock);
    }
    
    /**
     * 创建库存
     */
    @Transactional
    public StockResponse createStock(StockCreateRequest request) {
        // 验证仓库是否存在
        Warehouse warehouse = warehouseRepository.findByIdAndDeletedFalse(request.getWarehouseId())
                .orElseThrow(() -> new BusinessException("仓库不存在"));
        
        // 检查同一仓库中是否已存在相同SKU的库存
        if (stockRepository.existsByWarehouseIdAndSkuAndDeletedFalse(request.getWarehouseId(), request.getSku())) {
            throw new BusinessException("该仓库中已存在相同SKU的库存");
        }
        
        // 创建库存实体
        Stock stock = new Stock();
        stock.setWarehouseId(request.getWarehouseId());
        stock.setSku(request.getSku());
        stock.setProductName(request.getProductName());
        stock.setSpecification(request.getProductSpec());
        stock.setUnit(request.getProductUnit());
        stock.setTotalQuantity(request.getTotalQuantity());
        stock.setAvailableQuantity(request.getAvailableQuantity());
        stock.setReservedQuantity(request.getReservedQuantity());
        stock.setSafetyStock(request.getSafetyStock());
        stock.setMaxStock(request.getMaxStock());
        stock.setLocationCode(request.getLocationCode());
        stock.setStatus(Stock.Status.NORMAL.getCode());
        stock.setRemark(request.getRemark());
        stock.setDeleted(false);
        
        // 保存库存
        stock = stockRepository.save(stock);
        
        log.info("创建库存成功: {} - {}", request.getSku(), request.getProductName());
        return convertToResponse(stock);
    }
    
    /**
     * 更新库存
     */
    @Transactional
    public StockResponse updateStock(StockUpdateRequest request) {
        // 查询现有库存
        Stock existingStock = stockRepository.findByIdAndDeletedFalse(request.getId())
                .orElseThrow(() -> new BusinessException("库存不存在"));
        
        // 检查版本号（乐观锁）
        if (!existingStock.getVersion().equals(request.getVersion())) {
            throw new BusinessException("库存已被其他用户修改，请刷新后重试");
        }
        
        // 验证仓库是否存在
        Warehouse warehouse = warehouseRepository.findByIdAndDeletedFalse(request.getWarehouseId())
                .orElseThrow(() -> new BusinessException("仓库不存在"));
        
        // 检查同一仓库中是否已存在相同SKU的库存（排除自己）
        stockRepository.findByWarehouseIdAndSkuAndDeletedFalse(request.getWarehouseId(), request.getSku())
                .ifPresent(stock -> {
                    if (!stock.getId().equals(request.getId())) {
                        throw new BusinessException("该仓库中已存在相同SKU的库存");
                    }
                });
        
        // 更新库存信息
        existingStock.setWarehouseId(request.getWarehouseId());
        existingStock.setSku(request.getSku());
        existingStock.setProductName(request.getProductName());
        existingStock.setSpecification(request.getProductSpec());
        existingStock.setUnit(request.getProductUnit());
        existingStock.setTotalQuantity(request.getTotalQuantity());
        existingStock.setAvailableQuantity(request.getAvailableQuantity());
        existingStock.setReservedQuantity(request.getReservedQuantity());
        existingStock.setSafetyStock(request.getSafetyStock());
        existingStock.setMaxStock(request.getMaxStock());
        existingStock.setLocationCode(request.getLocationCode());
        if (request.getStatus() != null) {
            existingStock.setStatus(request.getStatus());
        }
        existingStock.setRemark(request.getRemark());
        
        // 保存更新
        existingStock = stockRepository.save(existingStock);
        
        log.info("更新库存成功: {} - {}", existingStock.getSku(), existingStock.getProductName());
        return convertToResponse(existingStock);
    }
    
    /**
     * 删除库存（逻辑删除）
     */
    @Transactional
    public void deleteStock(Long id) {
        Stock stock = stockRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("库存不存在"));
        
        stock.setDeleted(true);
        stockRepository.save(stock);
        log.info("删除库存成功: {} - {}", stock.getSku(), stock.getProductName());
    }
    
    /**
     * 转换为响应DTO
     */
    private StockResponse convertToResponse(Stock stock) {
        return StockResponse.builder()
                .id(stock.getId())
                .warehouseId(stock.getWarehouseId())
                .warehouseName(getWarehouseName(stock.getWarehouseId()))
                .sku(stock.getSku())
                .productName(stock.getProductName())
                .productSpec(stock.getSpecification())
                .productUnit(stock.getUnit())
                .productCategory("")
                .totalQuantity(stock.getTotalQuantity())
                .availableQuantity(stock.getAvailableQuantity())
                .reservedQuantity(stock.getReservedQuantity())
                .safetyStock(stock.getSafetyStock())
                .maxStock(stock.getMaxStock())
                .minStock(0)
                .unitWeight(BigDecimal.ZERO)
                .unitVolume(BigDecimal.ZERO)
                .unitCost(BigDecimal.ZERO)
                .totalWeight(BigDecimal.ZERO)
                .totalVolume(BigDecimal.ZERO)
                .totalValue(BigDecimal.ZERO)
                .status(stock.getStatus())
                .statusName(Stock.Status.getNameByCode(stock.getStatus()))
                .locationCode(stock.getLocationCode())
                .productionDate(null)
                .expiryDate(null)
                .batchNo("")
                .supplierId(null)
                .supplierName("")
                .lastInTime(null)
                .lastOutTime(null)
                .isLowStock(stock.isBelowSafetyStock())
                .isZeroStock(stock.getTotalQuantity() == 0)
                .isNearExpiry(false)
                .remark(stock.getRemark())
                .createdAt(stock.getCreatedAt())
                .updatedAt(stock.getUpdatedAt())
                .createdBy(stock.getCreatedBy())
                .updatedBy(stock.getUpdatedBy())
                .version(stock.getVersion())
                .build();
    }
    
    /**
     * 获取仓库名称
     */
    private String getWarehouseName(Long warehouseId) {
        if (warehouseId == null) {
            return "";
        }
        return warehouseRepository.findByIdAndDeletedFalse(warehouseId)
                .map(Warehouse::getName)
                .orElse("");
    }
}
