package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据字典项实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_dict_item", 
    indexes = {
        @Index(name = "idx_dict_type_id", columnList = "dict_type_id"),
        @Index(name = "idx_dict_code", columnList = "dict_code"),
        @Index(name = "idx_item_code", columnList = "item_code"),
        @Index(name = "idx_sort_order", columnList = "sort_order")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_dict_item", columnNames = {"dict_code", "item_code"})
    }
)
public class DictItem extends BaseEntity {
    
    /**
     * 字典类型ID
     */
    @NotNull(message = "字典类型ID不能为空")
    @Column(name = "dict_type_id", nullable = false)
    private Long dictTypeId;
    
    /**
     * 字典类型编码
     */
    @NotBlank(message = "字典类型编码不能为空")
    @Column(name = "dict_code", nullable = false, length = 50)
    private String dictCode;
    
    /**
     * 字典项编码
     */
    @NotBlank(message = "字典项编码不能为空")
    @Column(name = "item_code", nullable = false, length = 50)
    private String itemCode;
    
    /**
     * 字典项名称
     */
    @NotBlank(message = "字典项名称不能为空")
    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;
    
    /**
     * 字典项值
     */
    @Column(name = "item_value", length = 200)
    private String itemValue;
    
    /**
     * 描述
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder;
    
    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    @Column(name = "status", nullable = false)
    private Boolean status;
}
