package com.lms.application.dto.system;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置响应
 */
@Data
@Builder
public class SystemConfigResponse {
    
    /**
     * 配置ID
     */
    private Long id;
    
    /**
     * 配置键
     */
    private String configKey;
    
    /**
     * 配置值
     */
    private String configValue;
    
    /**
     * 配置名称
     */
    private String configName;
    
    /**
     * 配置分组
     */
    private String configGroup;
    
    /**
     * 配置分组名称
     */
    private String configGroupName;
    
    /**
     * 配置类型
     */
    private String configType;
    
    /**
     * 配置类型名称
     */
    private String configTypeName;
    
    /**
     * 配置描述
     */
    private String description;
    
    /**
     * 是否系统配置
     */
    private Boolean isSystem;
    
    /**
     * 是否加密存储
     */
    private Boolean isEncrypted;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 版本号
     */
    private Long version;
}
