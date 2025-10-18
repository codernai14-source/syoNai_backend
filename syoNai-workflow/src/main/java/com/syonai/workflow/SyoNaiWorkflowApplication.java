package com.syonai.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 工作流服务启动类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@SpringBootApplication(scanBasePackages = "com.syonai")
@EnableDiscoveryClient
@EnableFeignClients
public class SyoNaiWorkflowApplication {
    public static void main(String[] args) {
        SpringApplication.run(SyoNaiWorkflowApplication.class, args);
    }
}