package com.lms.domain.repository;

import com.lms.domain.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 系统配置仓储接口
 */
@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long>, JpaSpecificationExecutor<SystemConfig> {
    
    /**
     * 根据配置键查询配置
     */
    Optional<SystemConfig> findByConfigKey(String configKey);
    
    /**
     * 根据配置分组查询配置列表
     */
    List<SystemConfig> findByConfigGroupOrderBySortOrderAsc(String configGroup);
    
    /**
     * 根据配置分组和是否系统配置查询
     */
    List<SystemConfig> findByConfigGroupAndIsSystemOrderBySortOrderAsc(String configGroup, Boolean isSystem);
    
    /**
     * 查询所有非系统配置
     */
    List<SystemConfig> findByIsSystemFalseOrderByConfigGroupAscSortOrderAsc();
    
    /**
     * 查询所有系统配置
     */
    List<SystemConfig> findByIsSystemTrueOrderByConfigGroupAscSortOrderAsc();
    
    /**
     * 根据配置键模糊查询
     */
    List<SystemConfig> findByConfigKeyContainingIgnoreCaseOrderBySortOrderAsc(String configKey);
    
    /**
     * 根据配置名称模糊查询
     */
    List<SystemConfig> findByConfigNameContainingIgnoreCaseOrderBySortOrderAsc(String configName);
    
    /**
     * 检查配置键是否存在
     */
    boolean existsByConfigKey(String configKey);
    
    /**
     * 获取配置值
     */
    @Query("SELECT sc.configValue FROM SystemConfig sc WHERE sc.configKey = :configKey")
    Optional<String> getConfigValue(@Param("configKey") String configKey);
    
    /**
     * 获取配置值，如果不存在则返回默认值
     */
    @Query("SELECT COALESCE(sc.configValue, :defaultValue) FROM SystemConfig sc WHERE sc.configKey = :configKey")
    String getConfigValueOrDefault(@Param("configKey") String configKey, @Param("defaultValue") String defaultValue);
    
    /**
     * 统计配置数量
     */
    long count();
    
    /**
     * 根据配置分组统计数量
     */
    long countByConfigGroup(String configGroup);
    
    /**
     * 统计系统配置数量
     */
    long countByIsSystemTrue();
    
    /**
     * 统计用户配置数量
     */
    long countByIsSystemFalse();
}
