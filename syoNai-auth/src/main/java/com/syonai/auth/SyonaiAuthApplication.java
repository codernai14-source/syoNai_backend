package com.syonai.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * 认证授权启动类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@EnableDiscoveryClient
@SpringBootApplication
public class SyonaiAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(SyonaiAuthApplication.class, args);
    }
}