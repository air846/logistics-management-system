package com.lms.domain.repository;

import com.lms.domain.entity.DictType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 数据字典类型仓储接口
 */
@Repository
public interface DictTypeRepository extends JpaRepository<DictType, Long>, JpaSpecificationExecutor<DictType> {
    
    /**
     * 根据字典编码查询
     */
    Optional<DictType> findByDictCode(String dictCode);
    
    /**
     * 根据状态查询
     */
    List<DictType> findByStatusOrderByCreatedAtDesc(Boolean status);
    
    /**
     * 根据是否系统字典查询
     */
    List<DictType> findByIsSystemOrderByCreatedAtDesc(Boolean isSystem);
    
    /**
     * 根据字典名称模糊查询
     */
    List<DictType> findByDictNameContainingIgnoreCaseOrderByCreatedAtDesc(String dictName);
    
    /**
     * 检查字典编码是否存在
     */
    boolean existsByDictCode(String dictCode);
    
    /**
     * 统计字典类型数量
     */
    long count();
    
    /**
     * 根据状态统计数量
     */
    long countByStatus(Boolean status);
    
    /**
     * 统计系统字典数量
     */
    long countByIsSystemTrue();
    
    /**
     * 统计用户字典数量
     */
    long countByIsSystemFalse();
}
