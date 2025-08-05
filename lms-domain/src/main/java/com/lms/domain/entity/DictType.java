package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据字典类型实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_dict_type", indexes = {
    @Index(name = "idx_dict_code", columnList = "dict_code", unique = true)
})
public class DictType extends BaseEntity {
    
    /**
     * 字典编码
     */
    @NotBlank(message = "字典编码不能为空")
    @Column(name = "dict_code", nullable = false, unique = true, length = 50)
    private String dictCode;
    
    /**
     * 字典名称
     */
    @NotBlank(message = "字典名称不能为空")
    @Column(name = "dict_name", nullable = false, length = 100)
    private String dictName;
    
    /**
     * 描述
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 是否系统字典
     */
    @NotNull(message = "是否系统字典不能为空")
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem;
    
    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    @Column(name = "status", nullable = false)
    private Boolean status;
}
