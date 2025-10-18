package com.syonai.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关启动类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@EnableDiscoveryClient
@SpringBootApplication
public class SyonaiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(SyonaiGatewayApplication.class, args);
    }
}