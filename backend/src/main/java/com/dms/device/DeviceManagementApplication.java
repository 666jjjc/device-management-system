package com.dms.device;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 设备管理系统 启动类
 *
 * <p>技术栈：Spring Boot 4.1 + Spring AI 2.0 + MyBatis-Plus 3.5 + MySQL 8 + Redis 7</p>
 */
@EnableAsync
@EnableTransactionManagement
@MapperScan("com.dms.device.mapper")
@SpringBootApplication
public class DeviceManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeviceManagementApplication.class, args);
        System.out.println("""
                ==================================================
                  设备管理系统 启动成功
                  接口地址: http://localhost:8080
                  前端地址: http://localhost:5173
                ==================================================
                """);
    }
}
