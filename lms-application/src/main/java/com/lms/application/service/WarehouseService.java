package com.lms.application.service;

import com.lms.application.dto.warehouse.*;
import com.lms.common.exception.BusinessException;
import com.lms.common.response.PageResponse;
import com.lms.domain.entity.Warehouse;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 仓库服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseService {
    
    private final WarehouseRepository warehouseRepository;
    
    /**
     * 分页查询仓库
     */
    @Transactional(readOnly = true)
    public PageResponse<WarehouseResponse> queryWarehouses(WarehouseQueryRequest request) {
        // 构建分页参数
        Sort sort = Sort.by(
            "desc".equalsIgnoreCase(request.getSortDirection()) ? 
            Sort.Direction.DESC : Sort.Direction.ASC,
            request.getSortField()
        );
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        
        // 构建查询条件
        Specification<Warehouse> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 仓库编码查询
            if (StringUtils.hasText(request.getCode())) {
                predicates.add(criteriaBuilder.like(root.get("code"), "%" + request.getCode() + "%"));
            }
            
            // 仓库名称模糊查询
            if (StringUtils.hasText(request.getName())) {
                predicates.add(criteriaBuilder.like(root.get("name"), "%" + request.getName() + "%"));
            }
            
            // 仓库类型查询
            if (request.getType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), request.getType()));
            }
            
            // 仓库状态查询
            if (request.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            
            // 管理员ID查询
            if (request.getManagerId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("managerId"), request.getManagerId()));
            }
            
            // 地址模糊查询
            if (StringUtils.hasText(request.getAddress())) {
                predicates.add(criteriaBuilder.like(root.get("address"), "%" + request.getAddress() + "%"));
            }
            
            // 联系人查询
            if (StringUtils.hasText(request.getContactPerson())) {
                predicates.add(criteriaBuilder.like(root.get("contactPerson"), "%" + request.getContactPerson() + "%"));
            }
            
            // 联系电话查询
            if (StringUtils.hasText(request.getContactPhone())) {
                predicates.add(criteriaBuilder.like(root.get("contactPhone"), "%" + request.getContactPhone() + "%"));
            }
            
            // 容量范围查询
            if (StringUtils.hasText(request.getMinCapacity())) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("capacity"), new BigDecimal(request.getMinCapacity())));
            }
            if (StringUtils.hasText(request.getMaxCapacity())) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("capacity"), new BigDecimal(request.getMaxCapacity())));
            }
            
            // 逻辑删除过滤
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        
        // 执行查询
        Page<Warehouse> page = warehouseRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<WarehouseResponse> content = page.getContent().stream()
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
     * 根据ID查询仓库
     */
    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("仓库不存在"));
        return convertToResponse(warehouse);
    }
    
    /**
     * 创建仓库
     */
    @Transactional
    public WarehouseResponse createWarehouse(WarehouseCreateRequest request) {
        // 检查仓库编码是否已存在
        if (warehouseRepository.existsByCodeAndDeletedFalse(request.getCode())) {
            throw new BusinessException("仓库编码已存在");
        }
        
        // 检查仓库名称是否已存在
        if (warehouseRepository.existsByNameAndDeletedFalse(request.getName())) {
            throw new BusinessException("仓库名称已存在");
        }
        
        // 创建仓库实体
        Warehouse warehouse = new Warehouse();
        warehouse.setCode(request.getCode());
        warehouse.setName(request.getName());
        warehouse.setType(request.getType());
        warehouse.setAddress(request.getAddress());
        warehouse.setManagerName(request.getContactPerson());
        warehouse.setManagerPhone(request.getContactPhone());
        warehouse.setManagerId(request.getManagerId());
        warehouse.setCapacity(request.getCapacity());
        warehouse.setUsedCapacity(BigDecimal.ZERO);
        warehouse.setLongitude(request.getLongitude());
        warehouse.setLatitude(request.getLatitude());
        warehouse.setStatus(Warehouse.Status.ENABLED.getCode());
        warehouse.setRemark(request.getDescription());
        warehouse.setDeleted(false);
        
        // 保存仓库
        warehouse = warehouseRepository.save(warehouse);
        
        log.info("创建仓库成功: {}", request.getCode());
        return convertToResponse(warehouse);
    }
    
    /**
     * 更新仓库
     */
    @Transactional
    public WarehouseResponse updateWarehouse(WarehouseUpdateRequest request) {
        // 查询现有仓库
        Warehouse existingWarehouse = warehouseRepository.findByIdAndDeletedFalse(request.getId())
                .orElseThrow(() -> new BusinessException("仓库不存在"));
        
        // 检查版本号（乐观锁）
        if (!existingWarehouse.getVersion().equals(request.getVersion())) {
            throw new BusinessException("仓库已被其他用户修改，请刷新后重试");
        }
        
        // 检查仓库编码是否已存在（排除自己）
        warehouseRepository.findByCodeAndDeletedFalse(request.getCode())
                .ifPresent(warehouse -> {
                    if (!warehouse.getId().equals(request.getId())) {
                        throw new BusinessException("仓库编码已存在");
                    }
                });
        
        // 检查仓库名称是否已存在（排除自己）
        warehouseRepository.findByNameAndDeletedFalse(request.getName())
                .ifPresent(warehouse -> {
                    if (!warehouse.getId().equals(request.getId())) {
                        throw new BusinessException("仓库名称已存在");
                    }
                });
        
        // 更新仓库信息
        existingWarehouse.setCode(request.getCode());
        existingWarehouse.setName(request.getName());
        existingWarehouse.setType(request.getType());
        existingWarehouse.setAddress(request.getAddress());
        existingWarehouse.setManagerName(request.getContactPerson());
        existingWarehouse.setManagerPhone(request.getContactPhone());
        existingWarehouse.setManagerId(request.getManagerId());
        existingWarehouse.setCapacity(request.getCapacity());
        existingWarehouse.setLongitude(request.getLongitude());
        existingWarehouse.setLatitude(request.getLatitude());
        if (request.getStatus() != null) {
            existingWarehouse.setStatus(request.getStatus());
        }
        existingWarehouse.setRemark(request.getDescription());
        
        // 保存更新
        existingWarehouse = warehouseRepository.save(existingWarehouse);
        
        log.info("更新仓库成功: {}", existingWarehouse.getCode());
        return convertToResponse(existingWarehouse);
    }
    
    /**
     * 删除仓库（逻辑删除）
     */
    @Transactional
    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("仓库不存在"));
        
        warehouse.setDeleted(true);
        warehouseRepository.save(warehouse);
        log.info("删除仓库成功: {}", warehouse.getCode());
    }
    
    /**
     * 更新仓库状态
     */
    @Transactional
    public void updateWarehouseStatus(Long id, Integer status) {
        Warehouse warehouse = warehouseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("仓库不存在"));
        
        warehouse.setStatus(status);
        warehouseRepository.save(warehouse);
        log.info("更新仓库状态成功: {} -> {}", warehouse.getCode(), status);
    }
    
    /**
     * 获取所有启用的仓库
     */
    @Transactional(readOnly = true)
    public List<WarehouseResponse> getAllActiveWarehouses() {
        List<Warehouse> warehouses = warehouseRepository.findAllActiveWarehouses();
        return warehouses.stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * 转换为响应DTO
     */
    private WarehouseResponse convertToResponse(Warehouse warehouse) {
        return WarehouseResponse.builder()
                .id(warehouse.getId())
                .code(warehouse.getCode())
                .name(warehouse.getName())
                .type(warehouse.getType())
                .typeName(Warehouse.Type.getNameByCode(warehouse.getType()))
                .address(warehouse.getAddress())
                .contactPerson(warehouse.getManagerName())
                .contactPhone(warehouse.getManagerPhone())
                .managerId(warehouse.getManagerId())
                .managerName(getManagerName(warehouse.getManagerId()))
                .capacity(warehouse.getCapacity())
                .usedCapacity(warehouse.getUsedCapacity())
                .remainingCapacity(warehouse.getAvailableCapacity())
                .usageRate(warehouse.getCapacityUsageRate().multiply(BigDecimal.valueOf(100)))
                .longitude(warehouse.getLongitude())
                .latitude(warehouse.getLatitude())
                .status(warehouse.getStatus())
                .statusName(Warehouse.Status.getNameByCode(warehouse.getStatus()))
                .description(warehouse.getRemark())
                .createdAt(warehouse.getCreatedAt())
                .updatedAt(warehouse.getUpdatedAt())
                .createdBy(warehouse.getCreatedBy())
                .updatedBy(warehouse.getUpdatedBy())
                .version(warehouse.getVersion())
                .build();
    }
    
    /**
     * 获取管理员姓名
     */
    private String getManagerName(Long managerId) {
        // TODO: 从用户服务获取管理员姓名
        return managerId != null ? "管理员" + managerId : null;
    }
}
