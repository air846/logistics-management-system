package com.lms.application.service;

import com.lms.application.dto.vehicle.VehicleCreateRequest;
import com.lms.application.dto.vehicle.VehicleQueryRequest;
import com.lms.application.dto.vehicle.VehicleResponse;
import com.lms.application.dto.vehicle.VehicleUpdateRequest;
import com.lms.common.response.PageResponse;
import com.lms.domain.entity.Vehicle;
import com.lms.domain.repository.VehicleRepository;
import jakarta.persistence.criteria.Predicate;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 车辆服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleService {
    
    private final VehicleRepository vehicleRepository;
    
    /**
     * 分页查询车辆
     */
    public PageResponse<VehicleResponse> queryVehicles(VehicleQueryRequest request) {
        // 构建查询条件
        Specification<Vehicle> spec = buildSpecification(request);
        
        // 构建分页和排序
        Sort sort = buildSort(request.getSortField(), request.getSortDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        
        // 执行查询
        Page<Vehicle> page = vehicleRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<VehicleResponse> responses = page.getContent().stream()
                .map(this::convertToResponse)
                .toList();
        
        return PageResponse.of(
                responses,
                page.getTotalElements(),
                (long) request.getPage(),
                (long) request.getSize()
        );
    }
    
    /**
     * 根据ID查询车辆
     */
    public Optional<VehicleResponse> getVehicleById(Long id) {
        return vehicleRepository.findByIdAndDeletedFalse(id)
                .map(this::convertToResponse);
    }
    
    /**
     * 创建车辆
     */
    @Transactional
    public VehicleResponse createVehicle(VehicleCreateRequest request) {
        // 检查车辆编号是否已存在
        if (vehicleRepository.existsByVehicleNoAndDeletedFalse(request.getVehicleNo())) {
            throw new IllegalArgumentException("车辆编号已存在: " + request.getVehicleNo());
        }
        
        // 检查车牌号是否已存在
        if (vehicleRepository.existsByLicensePlateAndDeletedFalse(request.getLicensePlate())) {
            throw new IllegalArgumentException("车牌号已存在: " + request.getLicensePlate());
        }
        
        // 检查驾驶员是否已分配车辆
        if (request.getDriverId() != null && vehicleRepository.existsByDriverIdAndDeletedFalse(request.getDriverId())) {
            throw new IllegalArgumentException("驾驶员已分配车辆: " + request.getDriverId());
        }
        
        // 创建车辆实体
        Vehicle vehicle = new Vehicle();
        copyProperties(request, vehicle);
        vehicle.setStatus(Vehicle.Status.AVAILABLE.getCode()); // 新车辆默认为可用状态
        
        // 保存车辆
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        log.info("创建车辆成功: {}", savedVehicle.getVehicleNo());
        return convertToResponse(savedVehicle);
    }
    
    /**
     * 更新车辆
     */
    @Transactional
    public VehicleResponse updateVehicle(VehicleUpdateRequest request) {
        // 查询车辆
        Vehicle vehicle = vehicleRepository.findByIdAndDeletedFalse(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("车辆不存在: " + request.getId()));
        
        // 检查版本号（乐观锁）
        if (!vehicle.getVersion().equals(request.getVersion())) {
            throw new IllegalStateException("车辆信息已被其他用户修改，请刷新后重试");
        }
        
        // 检查车辆编号是否已存在（排除自己）
        vehicleRepository.findByVehicleNoAndDeletedFalse(request.getVehicleNo())
                .ifPresent(existingVehicle -> {
                    if (!existingVehicle.getId().equals(request.getId())) {
                        throw new IllegalArgumentException("车辆编号已存在: " + request.getVehicleNo());
                    }
                });
        
        // 检查车牌号是否已存在（排除自己）
        vehicleRepository.findByLicensePlateAndDeletedFalse(request.getLicensePlate())
                .ifPresent(existingVehicle -> {
                    if (!existingVehicle.getId().equals(request.getId())) {
                        throw new IllegalArgumentException("车牌号已存在: " + request.getLicensePlate());
                    }
                });
        
        // 检查驾驶员是否已分配车辆（排除自己）
        if (request.getDriverId() != null) {
            vehicleRepository.findByDriverIdAndDeletedFalse(request.getDriverId())
                    .ifPresent(existingVehicle -> {
                        if (!existingVehicle.getId().equals(request.getId())) {
                            throw new IllegalArgumentException("驾驶员已分配车辆: " + request.getDriverId());
                        }
                    });
        }
        
        // 更新车辆信息
        copyProperties(request, vehicle);
        if (request.getStatus() != null) {
            vehicle.setStatus(request.getStatus());
        }
        
        // 保存车辆
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        log.info("更新车辆成功: {}", savedVehicle.getVehicleNo());
        return convertToResponse(savedVehicle);
    }
    
    /**
     * 删除车辆
     */
    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("车辆不存在: " + id));
        
        // 检查车辆是否在使用中
        if (Vehicle.Status.IN_USE.getCode().equals(vehicle.getStatus())) {
            throw new IllegalStateException("车辆正在使用中，无法删除");
        }
        
        // 软删除
        vehicle.setDeleted(true);
        vehicleRepository.save(vehicle);
        
        log.info("删除车辆成功: {}", vehicle.getVehicleNo());
    }
    
    /**
     * 获取所有可用车辆
     */
    public List<VehicleResponse> getAvailableVehicles() {
        return vehicleRepository.findAllAvailableVehicles().stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * 获取即将年检到期的车辆
     */
    public List<VehicleResponse> getVehiclesWithInspectionExpiringSoon() {
        LocalDate now = LocalDate.now();
        LocalDate endDate = now.plusDays(30);
        return vehicleRepository.findVehiclesWithInspectionExpiringSoon(now, endDate).stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * 获取即将保险到期的车辆
     */
    public List<VehicleResponse> getVehiclesWithInsuranceExpiringSoon() {
        LocalDate now = LocalDate.now();
        LocalDate endDate = now.plusDays(30);
        return vehicleRepository.findVehiclesWithInsuranceExpiringSoon(now, endDate).stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * 构建查询条件
     */
    private Specification<Vehicle> buildSpecification(VehicleQueryRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 基础条件：未删除
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            
            // 车辆编号
            if (StringUtils.hasText(request.getVehicleNo())) {
                predicates.add(criteriaBuilder.like(root.get("vehicleNo"), "%" + request.getVehicleNo() + "%"));
            }
            
            // 车牌号
            if (StringUtils.hasText(request.getLicensePlate())) {
                predicates.add(criteriaBuilder.like(root.get("licensePlate"), "%" + request.getLicensePlate() + "%"));
            }
            
            // 车辆类型
            if (request.getVehicleType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("vehicleType"), request.getVehicleType()));
            }
            
            // 车辆品牌
            if (StringUtils.hasText(request.getBrand())) {
                predicates.add(criteriaBuilder.like(root.get("brand"), "%" + request.getBrand() + "%"));
            }
            
            // 车辆型号
            if (StringUtils.hasText(request.getModel())) {
                predicates.add(criteriaBuilder.like(root.get("model"), "%" + request.getModel() + "%"));
            }
            
            // 驾驶员ID
            if (request.getDriverId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("driverId"), request.getDriverId()));
            }
            
            // 驾驶员姓名
            if (StringUtils.hasText(request.getDriverName())) {
                predicates.add(criteriaBuilder.like(root.get("driverName"), "%" + request.getDriverName() + "%"));
            }
            
            // 车辆状态
            if (request.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            
            // 燃油类型
            if (request.getFuelType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("fuelType"), request.getFuelType()));
            }
            
            // 即将年检到期
            if (Boolean.TRUE.equals(request.getInspectionExpiringSoon())) {
                LocalDate now = LocalDate.now();
                LocalDate endDate = now.plusDays(30);
                predicates.add(criteriaBuilder.between(root.get("inspectionExpireDate"), now, endDate));
            }
            
            // 即将保险到期
            if (Boolean.TRUE.equals(request.getInsuranceExpiringSoon())) {
                LocalDate now = LocalDate.now();
                LocalDate endDate = now.plusDays(30);
                predicates.add(criteriaBuilder.between(root.get("insuranceExpireDate"), now, endDate));
            }
            
            // 年检已过期
            if (Boolean.TRUE.equals(request.getInspectionExpired())) {
                predicates.add(criteriaBuilder.lessThan(root.get("inspectionExpireDate"), LocalDate.now()));
            }
            
            // 保险已过期
            if (Boolean.TRUE.equals(request.getInsuranceExpired())) {
                predicates.add(criteriaBuilder.lessThan(root.get("insuranceExpireDate"), LocalDate.now()));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
    
    /**
     * 构建排序
     */
    private Sort buildSort(String sortField, String sortDirection) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, sortField);
    }
    
    /**
     * 复制属性
     */
    private void copyProperties(VehicleCreateRequest request, Vehicle vehicle) {
        vehicle.setVehicleNo(request.getVehicleNo());
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setColor(request.getColor());
        vehicle.setEngineNo(request.getEngineNo());
        vehicle.setVin(request.getVin());
        vehicle.setLoadCapacity(request.getLoadCapacity());
        vehicle.setCargoVolume(request.getCargoVolume());
        vehicle.setFuelType(request.getFuelType());
        vehicle.setPurchaseDate(request.getPurchaseDate());
        vehicle.setPurchasePrice(request.getPurchasePrice());
        vehicle.setDriverId(request.getDriverId());
        vehicle.setDriverName(request.getDriverName());
        vehicle.setDriverPhone(request.getDriverPhone());
        vehicle.setCurrentLocation(request.getCurrentLocation());
        vehicle.setLongitude(request.getLongitude());
        vehicle.setLatitude(request.getLatitude());
        vehicle.setTotalMileage(request.getTotalMileage());
        vehicle.setInspectionExpireDate(request.getInspectionExpireDate());
        vehicle.setInsuranceExpireDate(request.getInsuranceExpireDate());
        vehicle.setRemark(request.getRemark());
    }
    
    /**
     * 转换为响应DTO
     */
    private VehicleResponse convertToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNo(vehicle.getVehicleNo())
                .licensePlate(vehicle.getLicensePlate())
                .vehicleType(vehicle.getVehicleType())
                .vehicleTypeName(Vehicle.VehicleType.getNameByCode(vehicle.getVehicleType()))
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .color(vehicle.getColor())
                .engineNo(vehicle.getEngineNo())
                .vin(vehicle.getVin())
                .loadCapacity(vehicle.getLoadCapacity())
                .cargoVolume(vehicle.getCargoVolume())
                .fuelType(vehicle.getFuelType())
                .fuelTypeName(Vehicle.FuelType.getNameByCode(vehicle.getFuelType()))
                .purchaseDate(vehicle.getPurchaseDate())
                .purchasePrice(vehicle.getPurchasePrice())
                .driverId(vehicle.getDriverId())
                .driverName(vehicle.getDriverName())
                .driverPhone(vehicle.getDriverPhone())
                .status(vehicle.getStatus())
                .statusName(Vehicle.Status.getNameByCode(vehicle.getStatus()))
                .currentLocation(vehicle.getCurrentLocation())
                .longitude(vehicle.getLongitude())
                .latitude(vehicle.getLatitude())
                .totalMileage(vehicle.getTotalMileage())
                .inspectionExpireDate(vehicle.getInspectionExpireDate())
                .insuranceExpireDate(vehicle.getInsuranceExpireDate())
                .isInspectionExpiringSoon(vehicle.isInspectionExpiringSoon())
                .isInsuranceExpiringSoon(vehicle.isInsuranceExpiringSoon())
                .isInspectionExpired(vehicle.isInspectionExpired())
                .isInsuranceExpired(vehicle.isInsuranceExpired())
                .remark(vehicle.getRemark())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .createdBy(vehicle.getCreatedBy())
                .updatedBy(vehicle.getUpdatedBy())
                .version(vehicle.getVersion())
                .build();
    }
}
