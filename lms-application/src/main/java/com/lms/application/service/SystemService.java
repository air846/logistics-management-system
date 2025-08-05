package com.lms.application.service;

import com.lms.application.dto.system.DictResponse;
import com.lms.application.dto.system.SystemConfigResponse;
import com.lms.domain.entity.DictItem;
import com.lms.domain.entity.DictType;
import com.lms.domain.entity.SystemConfig;
import com.lms.domain.repository.DictItemRepository;
import com.lms.domain.repository.DictTypeRepository;
import com.lms.domain.repository.SystemConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 系统设置服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemService {
    
    private final SystemConfigRepository systemConfigRepository;
    private final DictTypeRepository dictTypeRepository;
    private final DictItemRepository dictItemRepository;
    
    /**
     * 获取所有系统配置
     */
    public Map<String, List<SystemConfigResponse>> getAllConfigs() {
        List<SystemConfig> configs = systemConfigRepository.findAll();
        
        return configs.stream()
                .map(this::convertToConfigResponse)
                .collect(Collectors.groupingBy(SystemConfigResponse::getConfigGroup));
    }
    
    /**
     * 根据分组获取配置
     */
    public List<SystemConfigResponse> getConfigsByGroup(String configGroup) {
        return systemConfigRepository.findByConfigGroupOrderBySortOrderAsc(configGroup)
                .stream()
                .map(this::convertToConfigResponse)
                .toList();
    }
    
    /**
     * 根据配置键获取配置
     */
    public Optional<SystemConfigResponse> getConfigByKey(String configKey) {
        return systemConfigRepository.findByConfigKey(configKey)
                .map(this::convertToConfigResponse);
    }
    
    /**
     * 获取配置值
     */
    public String getConfigValue(String configKey) {
        return systemConfigRepository.getConfigValue(configKey).orElse("");
    }
    
    /**
     * 获取配置值，如果不存在则返回默认值
     */
    public String getConfigValue(String configKey, String defaultValue) {
        return systemConfigRepository.getConfigValueOrDefault(configKey, defaultValue);
    }
    
    /**
     * 更新配置值
     */
    @Transactional
    public boolean updateConfigValue(String configKey, String configValue) {
        Optional<SystemConfig> configOpt = systemConfigRepository.findByConfigKey(configKey);
        if (configOpt.isPresent()) {
            SystemConfig config = configOpt.get();
            config.setConfigValue(configValue);
            systemConfigRepository.save(config);
            return true;
        }
        return false;
    }
    
    /**
     * 批量更新配置
     */
    @Transactional
    public void batchUpdateConfigs(Map<String, String> configMap) {
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            updateConfigValue(entry.getKey(), entry.getValue());
        }
    }
    
    /**
     * 获取所有数据字典
     */
    public List<DictResponse> getAllDicts() {
        List<DictType> dictTypes = dictTypeRepository.findByStatusOrderByCreatedAtDesc(true);
        
        return dictTypes.stream()
                .map(this::convertToDictResponse)
                .toList();
    }
    
    /**
     * 根据字典编码获取字典项
     */
    public List<DictResponse.DictItemResponse> getDictItems(String dictCode) {
        return dictItemRepository.findByDictCodeAndStatusTrueOrderBySortOrderAsc(dictCode)
                .stream()
                .map(this::convertToDictItemResponse)
                .toList();
    }
    
    /**
     * 根据字典编码和项值获取项名称
     */
    public String getDictItemName(String dictCode, String itemValue) {
        return dictItemRepository.getItemNameByCodeAndValue(dictCode, itemValue).orElse("");
    }
    
    /**
     * 获取系统统计信息
     */
    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 配置统计
        long totalConfigs = systemConfigRepository.count();
        long systemConfigs = systemConfigRepository.countByIsSystemTrue();
        long userConfigs = systemConfigRepository.countByIsSystemFalse();
        
        statistics.put("totalConfigs", totalConfigs);
        statistics.put("systemConfigs", systemConfigs);
        statistics.put("userConfigs", userConfigs);
        
        // 字典统计
        long totalDictTypes = dictTypeRepository.count();
        long systemDictTypes = dictTypeRepository.countByIsSystemTrue();
        long userDictTypes = dictTypeRepository.countByIsSystemFalse();
        long totalDictItems = dictItemRepository.count();
        
        statistics.put("totalDictTypes", totalDictTypes);
        statistics.put("systemDictTypes", systemDictTypes);
        statistics.put("userDictTypes", userDictTypes);
        statistics.put("totalDictItems", totalDictItems);
        
        // 配置分组统计
        Map<String, Long> groupStats = new HashMap<>();
        groupStats.put("SYSTEM", systemConfigRepository.countByConfigGroup("SYSTEM"));
        groupStats.put("BUSINESS", systemConfigRepository.countByConfigGroup("BUSINESS"));
        groupStats.put("SECURITY", systemConfigRepository.countByConfigGroup("SECURITY"));
        groupStats.put("NOTIFICATION", systemConfigRepository.countByConfigGroup("NOTIFICATION"));
        
        statistics.put("configGroupStats", groupStats);
        
        return statistics;
    }
    
    /**
     * 转换为系统配置响应
     */
    private SystemConfigResponse convertToConfigResponse(SystemConfig config) {
        return SystemConfigResponse.builder()
                .id(config.getId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .configName(config.getConfigName())
                .configGroup(config.getConfigGroup())
                .configGroupName(SystemConfig.ConfigGroup.getNameByCode(config.getConfigGroup()))
                .configType(config.getConfigType())
                .configTypeName(SystemConfig.ConfigType.getNameByCode(config.getConfigType()))
                .description(config.getDescription())
                .isSystem(config.getIsSystem())
                .isEncrypted(config.getIsEncrypted())
                .sortOrder(config.getSortOrder())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .createdBy(config.getCreatedBy())
                .updatedBy(config.getUpdatedBy())
                .version(config.getVersion())
                .build();
    }
    
    /**
     * 转换为数据字典响应
     */
    private DictResponse convertToDictResponse(DictType dictType) {
        List<DictItem> items = dictItemRepository.findByDictTypeIdAndStatusTrueOrderBySortOrderAsc(dictType.getId());
        
        return DictResponse.builder()
                .id(dictType.getId())
                .dictCode(dictType.getDictCode())
                .dictName(dictType.getDictName())
                .description(dictType.getDescription())
                .isSystem(dictType.getIsSystem())
                .status(dictType.getStatus())
                .items(items.stream().map(this::convertToDictItemResponse).toList())
                .createdAt(dictType.getCreatedAt())
                .updatedAt(dictType.getUpdatedAt())
                .createdBy(dictType.getCreatedBy())
                .updatedBy(dictType.getUpdatedBy())
                .version(dictType.getVersion())
                .build();
    }
    
    /**
     * 转换为数据字典项响应
     */
    private DictResponse.DictItemResponse convertToDictItemResponse(DictItem item) {
        return DictResponse.DictItemResponse.builder()
                .id(item.getId())
                .dictTypeId(item.getDictTypeId())
                .dictCode(item.getDictCode())
                .itemCode(item.getItemCode())
                .itemName(item.getItemName())
                .itemValue(item.getItemValue())
                .description(item.getDescription())
                .sortOrder(item.getSortOrder())
                .status(item.getStatus())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .createdBy(item.getCreatedBy())
                .updatedBy(item.getUpdatedBy())
                .version(item.getVersion())
                .build();
    }
}
