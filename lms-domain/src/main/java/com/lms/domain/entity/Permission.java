package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_permission", indexes = {
    @Index(name = "idx_permission_code", columnList = "code", unique = true),
    @Index(name = "idx_parent_id", columnList = "parent_id")
})
public class Permission extends BaseEntity {
    
    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;
    
    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    /**
     * 权限描述
     */
    @Column(name = "description", length = 255)
    private String description;
    
    /**
     * 权限类型：1-菜单，2-按钮，3-接口
     */
    @Column(name = "type", nullable = false)
    private Integer type;
    
    /**
     * 父权限ID
     */
    @Column(name = "parent_id")
    private Long parentId;
    
    /**
     * 权限路径
     */
    @Column(name = "path", length = 255)
    private String path;
    
    /**
     * 权限图标
     */
    @Column(name = "icon", length = 100)
    private String icon;
    
    /**
     * 排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    /**
     * 权限状态：0-禁用，1-启用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 权限类型枚举
     */
    public enum Type {
        MENU(1, "菜单"),
        BUTTON(2, "按钮"),
        API(3, "接口");
        
        private final Integer code;
        private final String desc;
        
        Type(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
    
    /**
     * 权限状态枚举
     */
    public enum Status {
        DISABLED(0, "禁用"),
        ENABLED(1, "启用");
        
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
    }
}
