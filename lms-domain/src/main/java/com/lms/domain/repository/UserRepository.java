package com.lms.domain.repository;

import com.lms.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户仓储接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户（未删除）
     */
    Optional<User> findByUsernameAndDeletedFalse(String username);
    
    /**
     * 根据ID查找用户（未删除）
     */
    Optional<User> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据手机号查找用户（未删除）
     */
    Optional<User> findByPhoneAndDeletedFalse(String phone);
    
    /**
     * 根据邮箱查找用户（未删除）
     */
    Optional<User> findByEmailAndDeletedFalse(String email);
    
    /**
     * 检查用户名是否存在（未删除）
     */
    boolean existsByUsernameAndDeletedFalse(String username);
    
    /**
     * 检查手机号是否存在（未删除）
     */
    boolean existsByPhoneAndDeletedFalse(String phone);
    
    /**
     * 检查邮箱是否存在（未删除）
     */
    boolean existsByEmailAndDeletedFalse(String email);
    
    /**
     * 分页查询用户（未删除）
     */
    Page<User> findByDeletedFalse(Pageable pageable);
    
    /**
     * 根据状态分页查询用户（未删除）
     */
    Page<User> findByStatusAndDeletedFalse(Integer status, Pageable pageable);
    
    /**
     * 根据用户名模糊查询（未删除）
     */
    @Query("SELECT u FROM User u WHERE u.deleted = false AND " +
           "(u.username LIKE %:keyword% OR u.realName LIKE %:keyword% OR u.phone LIKE %:keyword%)")
    Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
