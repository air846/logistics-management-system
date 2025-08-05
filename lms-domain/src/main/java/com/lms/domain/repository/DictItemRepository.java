package com.lms.domain.repository;

import com.lms.domain.entity.DictItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 数据字典项仓储接口
 */
@Repository
public interface DictItemRepository extends JpaRepository<DictItem, Long>, JpaSpecificationExecutor<DictItem> {
    
    /**
     * 根据字典类型ID查询字典项
     */
    List<DictItem> findByDictTypeIdAndStatusTrueOrderBySortOrderAsc(Long dictTypeId);
    
    /**
     * 根据字典编码查询字典项
     */
    List<DictItem> findByDictCodeAndStatusTrueOrderBySortOrderAsc(String dictCode);
    
    /**
     * 根据字典编码和项编码查询
     */
    Optional<DictItem> findByDictCodeAndItemCode(String dictCode, String itemCode);
    
    /**
     * 根据字典编码和项值查询
     */
    Optional<DictItem> findByDictCodeAndItemValue(String dictCode, String itemValue);
    
    /**
     * 根据字典类型ID和状态查询
     */
    List<DictItem> findByDictTypeIdAndStatusOrderBySortOrderAsc(Long dictTypeId, Boolean status);
    
    /**
     * 根据字典编码和状态查询
     */
    List<DictItem> findByDictCodeAndStatusOrderBySortOrderAsc(String dictCode, Boolean status);
    
    /**
     * 根据字典项名称模糊查询
     */
    List<DictItem> findByItemNameContainingIgnoreCaseOrderBySortOrderAsc(String itemName);
    
    /**
     * 检查字典项是否存在
     */
    boolean existsByDictCodeAndItemCode(String dictCode, String itemCode);
    
    /**
     * 根据字典类型ID删除所有字典项
     */
    void deleteByDictTypeId(Long dictTypeId);
    
    /**
     * 根据字典编码删除所有字典项
     */
    void deleteByDictCode(String dictCode);
    
    /**
     * 获取字典项名称
     */
    @Query("SELECT di.itemName FROM DictItem di WHERE di.dictCode = :dictCode AND di.itemValue = :itemValue AND di.status = true")
    Optional<String> getItemNameByCodeAndValue(@Param("dictCode") String dictCode, @Param("itemValue") String itemValue);
    
    /**
     * 获取字典项值
     */
    @Query("SELECT di.itemValue FROM DictItem di WHERE di.dictCode = :dictCode AND di.itemCode = :itemCode AND di.status = true")
    Optional<String> getItemValueByCodeAndItemCode(@Param("dictCode") String dictCode, @Param("itemCode") String itemCode);
    
    /**
     * 统计字典项数量
     */
    long count();
    
    /**
     * 根据字典类型ID统计数量
     */
    long countByDictTypeId(Long dictTypeId);
    
    /**
     * 根据字典编码统计数量
     */
    long countByDictCode(String dictCode);
    
    /**
     * 根据状态统计数量
     */
    long countByStatus(Boolean status);
}
