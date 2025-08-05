package com.lms.config;

import com.lms.domain.entity.Role;
import com.lms.domain.entity.User;
import com.lms.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;

/**
 * 应用启动数据初始化
 * 创建默认管理员账号，便于首次登录。
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void run(String... args) {
        userRepository.findByUsernameAndDeletedFalse("admin").ifPresentOrElse(user -> {
            if (!passwordEncoder.matches("123456", user.getPassword())) {
                user.setPassword(passwordEncoder.encode("123456"));
                userRepository.save(user);
                log.warn("\uD83D\uDEA7 已重置管理员密码为 123456，请尽快修改！");
            } else {
                log.info("\uD83D\uDD13 默认管理员已存在，密码已匹配");
            }
        }, () -> {
            // 创建管理员角色
            Role adminRole = new Role();
            adminRole.setCode("ADMIN");
            adminRole.setName("系统管理员");
            adminRole.setStatus(Role.Status.ENABLED.getCode());
            em.persist(adminRole);

            // 创建管理员用户
            User admin = new User();
            admin.setUsername("admin");
            admin.setRealName("系统管理员");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setStatus(User.Status.ENABLED.getCode());
            admin.setRoles(Collections.singleton(adminRole));
            userRepository.save(admin);

            log.warn("\uD83D\uDEA7 已创建默认管理员: admin / 123456，请尽快修改密码！");
        });
    }
} 