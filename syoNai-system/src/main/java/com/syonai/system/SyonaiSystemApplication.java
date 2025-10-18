package com.syonai.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 系统管理启动类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@EnableDiscoveryClient
@MapperScan("com.syonai.system.mapper")
@SpringBootApplication
public class SyonaiSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(SyonaiSystemApplication.class, args);
    }
}