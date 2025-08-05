package com.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 物流管理系统启动类
 */
@SpringBootApplication
@EnableAsync
@EnableTransactionManagement
public class LmsApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LmsApplication.class, args);
    }
}
