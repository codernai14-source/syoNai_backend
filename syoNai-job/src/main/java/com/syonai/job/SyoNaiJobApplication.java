package com.syonai.job;

import com.aizuda.snailjob.client.starter.EnableSnailJob;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 任务调度服务启动类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@SpringBootApplication(scanBasePackages = "com.syonai")
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
@EnableSnailJob
public class SyoNaiJobApplication {
    public static void main(String[] args) {
        SpringApplication.run(SyoNaiJobApplication.class, args);
    }
}