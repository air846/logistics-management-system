package com.lms.application.service;

import com.lms.application.dto.order.*;
import com.lms.common.response.PageResponse;
import com.lms.domain.entity.Order;
import com.lms.domain.repository.OrderRepository;
import com.lms.common.exception.BusinessException;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 订单服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    
    /**
     * 分页查询订单
     */
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> queryOrders(OrderQueryRequest request) {
        // 构建分页参数
        Sort sort = Sort.by(
            "desc".equalsIgnoreCase(request.getSortDirection()) ? 
            Sort.Direction.DESC : Sort.Direction.ASC,
            request.getSortField()
        );
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        
        // 构建查询条件
        Specification<Order> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 订单号模糊查询
            if (StringUtils.hasText(request.getOrderNo())) {
                predicates.add(criteriaBuilder.like(root.get("orderNo"), "%" + request.getOrderNo() + "%"));
            }
            
            // 客户名称模糊查询
            if (StringUtils.hasText(request.getCustomerName())) {
                predicates.add(criteriaBuilder.like(root.get("customerName"), "%" + request.getCustomerName() + "%"));
            }
            
            // 客户电话查询
            if (StringUtils.hasText(request.getCustomerPhone())) {
                predicates.add(criteriaBuilder.like(root.get("customerPhone"), "%" + request.getCustomerPhone() + "%"));
            }
            
            // 订单状态查询
            if (request.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            
            // 起始地址模糊查询
            if (StringUtils.hasText(request.getSourceAddress())) {
                predicates.add(criteriaBuilder.like(root.get("sourceAddress"), "%" + request.getSourceAddress() + "%"));
            }
            
            // 目的地址模糊查询
            if (StringUtils.hasText(request.getDestinationAddress())) {
                predicates.add(criteriaBuilder.like(root.get("destinationAddress"), "%" + request.getDestinationAddress() + "%"));
            }
            
            // 创建时间范围查询
            if (request.getCreatedAtStart() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), request.getCreatedAtStart()));
            }
            if (request.getCreatedAtEnd() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), request.getCreatedAtEnd()));
            }
            
            // 逻辑删除过滤
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        
        // 执行查询
        Page<Order> page = orderRepository.findAll(spec, pageable);
        
        // 转换为响应DTO
        List<OrderResponse> content = page.getContent().stream()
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
     * 根据ID查询订单
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        return convertToResponse(order);
    }
    
    /**
     * 创建订单
     */
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        // 生成订单号
        String orderNo = generateOrderNo();
        
        // 创建订单实体
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setCustomerId(request.getCustomerId());
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setSourceAddress(request.getSourceAddress());
        order.setSourceContact(request.getSourceContact());
        order.setSourcePhone(request.getSourcePhone());
        order.setDestinationAddress(request.getDestinationAddress());
        order.setDestinationContact(request.getDestinationContact());
        order.setDestinationPhone(request.getDestinationPhone());
        order.setStatus(Order.Status.PENDING.getCode());
        order.setEstimatedFee(request.getEstimatedFee());
        order.setTotalWeight(request.getTotalWeight());
        order.setTotalVolume(request.getTotalVolume());
        order.setRequiredDeliveryTime(request.getRequiredDeliveryTime());
        order.setRemark(request.getRemarks());
        order.setDeleted(false);
        
        // 保存订单
        order = orderRepository.save(order);
        
        log.info("创建订单成功: {}", orderNo);
        return convertToResponse(order);
    }
    
    /**
     * 更新订单
     */
    @Transactional
    public OrderResponse updateOrder(OrderUpdateRequest request) {
        // 查询现有订单
        Order existingOrder = orderRepository.findByIdAndDeletedFalse(request.getId())
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        // 检查版本号（乐观锁）
        if (!existingOrder.getVersion().equals(request.getVersion())) {
            throw new BusinessException("订单已被其他用户修改，请刷新后重试");
        }
        
        // 更新订单信息
        existingOrder.setCustomerId(request.getCustomerId());
        existingOrder.setCustomerName(request.getCustomerName());
        existingOrder.setCustomerPhone(request.getCustomerPhone());
        existingOrder.setSourceAddress(request.getSourceAddress());
        existingOrder.setSourceContact(request.getSourceContact());
        existingOrder.setSourcePhone(request.getSourcePhone());
        existingOrder.setDestinationAddress(request.getDestinationAddress());
        existingOrder.setDestinationContact(request.getDestinationContact());
        existingOrder.setDestinationPhone(request.getDestinationPhone());
        if (request.getStatus() != null) {
            existingOrder.setStatus(request.getStatus());
        }
        existingOrder.setEstimatedFee(request.getEstimatedFee());
        existingOrder.setTotalWeight(request.getTotalWeight());
        existingOrder.setTotalVolume(request.getTotalVolume());
        existingOrder.setRequiredDeliveryTime(request.getRequiredDeliveryTime());
        existingOrder.setRemark(request.getRemarks());
        // 审计字段由Spring Data JPA自动处理
        
        // 保存更新
        existingOrder = orderRepository.save(existingOrder);
        
        log.info("更新订单成功: {}", existingOrder.getOrderNo());
        return convertToResponse(existingOrder);
    }
    
    /**
     * 删除订单（逻辑删除）
     */
    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        order.setDeleted(true);
        // 审计字段由Spring Data JPA自动处理
        
        orderRepository.save(order);
        log.info("删除订单成功: {}", order.getOrderNo());
    }
    
    /**
     * 更新订单状态
     */
    @Transactional
    public void updateOrderStatus(Long id, Integer status) {
        Order order = orderRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        order.setStatus(status);
        // 审计字段由Spring Data JPA自动处理
        
        orderRepository.save(order);
        log.info("更新订单状态成功: {} -> {}", order.getOrderNo(), status);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
        return "ORD" + dateStr + timeStr + String.format("%03d", (int)(Math.random() * 1000));
    }
    
    /**
     * 转换为响应DTO
     */
    private OrderResponse convertToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .customerId(order.getCustomerId())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .sourceAddress(order.getSourceAddress())
                .sourceContact(order.getSourceContact())
                .sourcePhone(order.getSourcePhone())
                .destinationAddress(order.getDestinationAddress())
                .destinationContact(order.getDestinationContact())
                .destinationPhone(order.getDestinationPhone())
                .status(order.getStatus())
                .statusName(Order.Status.getNameByCode(order.getStatus()))
                .estimatedFee(order.getEstimatedFee())
                .totalWeight(order.getTotalWeight())
                .totalVolume(order.getTotalVolume())
                .requiredDeliveryTime(order.getRequiredDeliveryTime())
                .remarks(order.getRemark())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .createdBy(order.getCreatedBy())
                .updatedBy(order.getUpdatedBy())
                .version(order.getVersion())
                .build();
    }
}
