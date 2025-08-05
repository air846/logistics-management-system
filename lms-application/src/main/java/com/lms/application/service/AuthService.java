package com.lms.application.service;

import com.lms.application.dto.auth.LoginRequest;
import com.lms.application.dto.auth.LoginResponse;
import com.lms.application.security.JwtTokenUtil;
import com.lms.application.security.UserPrincipal;
import com.lms.common.exception.BusinessException;
import com.lms.domain.entity.User;
import com.lms.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserRepository userRepository;
    
    @Value("${lms.jwt.expiration}")
    private Long jwtExpiration;
    
    /**
     * 用户登录
     */
    @Transactional
    public LoginResponse login(LoginRequest loginRequest) {
        try {
            // 认证用户
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );
            
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            
            // 更新最后登录时间
            updateLastLoginTime(userPrincipal.getId());
            
            // 生成JWT令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userPrincipal.getId());
            claims.put("realName", userPrincipal.getRealName());
            
            String accessToken = jwtTokenUtil.generateToken(userPrincipal, claims);
            String refreshToken = jwtTokenUtil.generateRefreshToken(userPrincipal);
            
            // 构建响应
            return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration / 1000)
                .userInfo(LoginResponse.UserInfo.builder()
                    .id(userPrincipal.getId())
                    .username(userPrincipal.getUsername())
                    .realName(userPrincipal.getRealName())
                    .phone(userPrincipal.getPhone())
                    .email(userPrincipal.getEmail())
                    .build())
                .build();
                
        } catch (AuthenticationException e) {
            log.warn("用户登录失败: {} - {}", loginRequest.getUsername(), e.getMessage());
            throw new BusinessException("用户名或密码错误");
        }
    }
    
    /**
     * 刷新令牌
     */
    public LoginResponse refreshToken(String refreshToken) {
        try {
            // 验证刷新令牌
            if (!jwtTokenUtil.isRefreshToken(refreshToken)) {
                throw new BusinessException("无效的刷新令牌");
            }
            
            String username = jwtTokenUtil.getUsernameFromToken(refreshToken);
            User user = userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
            
            if (user.getStatus() != User.Status.ENABLED.getCode()) {
                throw new BusinessException("用户已被禁用");
            }
            
            // 生成新的访问令牌
            UserPrincipal userPrincipal = UserPrincipal.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .enabled(true)
                .build();
            
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getId());
            claims.put("realName", user.getRealName());
            
            String newAccessToken = jwtTokenUtil.generateToken(userPrincipal, claims);
            String newRefreshToken = jwtTokenUtil.generateRefreshToken(userPrincipal);
            
            return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration / 1000)
                .userInfo(LoginResponse.UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .realName(user.getRealName())
                    .phone(user.getPhone())
                    .email(user.getEmail())
                    .build())
                .build();
                
        } catch (Exception e) {
            log.warn("刷新令牌失败: {}", e.getMessage());
            throw new BusinessException("刷新令牌失败");
        }
    }
    
    /**
     * 用户登出
     */
    public void logout(String token) {
        // 在实际应用中，可以将token加入黑名单
        // 这里简单记录日志
        try {
            String username = jwtTokenUtil.getUsernameFromToken(token);
            log.info("用户 {} 已登出", username);
        } catch (Exception e) {
            log.warn("登出时解析token失败: {}", e.getMessage());
        }
    }
    
    /**
     * 更新最后登录时间
     */
    private void updateLastLoginTime(Long userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                user.setLastLoginAt(LocalDateTime.now());
                userRepository.save(user);
            }
        } catch (Exception e) {
            log.warn("更新最后登录时间失败: {}", e.getMessage());
        }
    }
}
