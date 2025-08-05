package com.lms.application.dto.system;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字典响应
 */
@Data
@Builder
public class DictResponse {
    
    /**
     * 字典类型ID
     */
    private Long id;
    
    /**
     * 字典编码
     */
    private String dictCode;
    
    /**
     * 字典名称
     */
    private String dictName;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 是否系统字典
     */
    private Boolean isSystem;
    
    /**
     * 状态
     */
    private Boolean status;
    
    /**
     * 字典项列表
     */
    private List<DictItemResponse> items;
    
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
    
    /**
     * 数据字典项响应
     */
    @Data
    @Builder
    public static class DictItemResponse {
        
        /**
         * 字典项ID
         */
        private Long id;
        
        /**
         * 字典类型ID
         */
        private Long dictTypeId;
        
        /**
         * 字典类型编码
         */
        private String dictCode;
        
        /**
         * 字典项编码
         */
        private String itemCode;
        
        /**
         * 字典项名称
         */
        private String itemName;
        
        /**
         * 字典项值
         */
        private String itemValue;
        
        /**
         * 描述
         */
        private String description;
        
        /**
         * 排序
         */
        private Integer sortOrder;
        
        /**
         * 状态
         */
        private Boolean status;
        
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
}
