package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_system_config", indexes = {
    @Index(name = "idx_config_key", columnList = "config_key", unique = true),
    @Index(name = "idx_config_group", columnList = "config_group"),
    @Index(name = "idx_sort_order", columnList = "sort_order")
})
public class SystemConfig extends BaseEntity {
    
    /**
     * 配置键
     */
    @NotBlank(message = "配置键不能为空")
    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;
    
    /**
     * 配置值
     */
    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;
    
    /**
     * 配置名称
     */
    @NotBlank(message = "配置名称不能为空")
    @Column(name = "config_name", nullable = false, length = 200)
    private String configName;
    
    /**
     * 配置分组
     */
    @NotBlank(message = "配置分组不能为空")
    @Column(name = "config_group", nullable = false, length = 50)
    private String configGroup;
    
    /**
     * 配置类型
     */
    @NotBlank(message = "配置类型不能为空")
    @Column(name = "config_type", nullable = false, length = 20)
    private String configType;
    
    /**
     * 配置描述
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 是否系统配置
     */
    @NotNull(message = "是否系统配置不能为空")
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem;
    
    /**
     * 是否加密存储
     */
    @NotNull(message = "是否加密存储不能为空")
    @Column(name = "is_encrypted", nullable = false)
    private Boolean isEncrypted;
    
    /**
     * 排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder;
    
    /**
     * 配置类型枚举
     */
    public enum ConfigType {
        STRING("STRING", "字符串"),
        NUMBER("NUMBER", "数字"),
        BOOLEAN("BOOLEAN", "布尔值"),
        JSON("JSON", "JSON对象");
        
        private final String code;
        private final String desc;
        
        ConfigType(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(String code) {
            if (code == null) {
                return "未知";
            }
            for (ConfigType type : values()) {
                if (type.code.equals(code)) {
                    return type.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 配置分组枚举
     */
    public enum ConfigGroup {
        SYSTEM("SYSTEM", "系统配置"),
        BUSINESS("BUSINESS", "业务配置"),
        SECURITY("SECURITY", "安全配置"),
        NOTIFICATION("NOTIFICATION", "通知配置");
        
        private final String code;
        private final String desc;
        
        ConfigGroup(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static String getNameByCode(String code) {
            if (code == null) {
                return "未知";
            }
            for (ConfigGroup group : values()) {
                if (group.code.equals(code)) {
                    return group.desc;
                }
            }
            return "未知";
        }
    }
    
    /**
     * 获取布尔值
     */
    public Boolean getBooleanValue() {
        if (configValue == null) {
            return false;
        }
        return "true".equalsIgnoreCase(configValue) || "1".equals(configValue);
    }
    
    /**
     * 获取整数值
     */
    public Integer getIntegerValue() {
        if (configValue == null) {
            return 0;
        }
        try {
            return Integer.parseInt(configValue);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    /**
     * 获取长整数值
     */
    public Long getLongValue() {
        if (configValue == null) {
            return 0L;
        }
        try {
            return Long.parseLong(configValue);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
    
    /**
     * 获取双精度值
     */
    public Double getDoubleValue() {
        if (configValue == null) {
            return 0.0;
        }
        try {
            return Double.parseDouble(configValue);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
