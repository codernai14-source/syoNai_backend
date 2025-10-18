package com.syonai.common.config;

import com.syonai.common.event.TenantConfigChangeEventListener;
import com.syonai.common.event.TenantConfigChangeEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 租户配置变更事件配置类
 * 用于配置事件发布器和监听器
 *
 * @author lyq
 * @since 2025-10-17
 */
@Configuration
@EnableAsync
public class TenantEventConfig {

    /**
     * 配置租户配置变更事件发布器
     *
     * @return 事件发布器实例
     */
    @Bean
    public TenantConfigChangeEventPublisher tenantConfigChangeEventPublisher() {
        return new TenantConfigChangeEventPublisher();
    }

    /**
     * 配置租户配置变更事件监听器
     *
     * @return 事件监听器实例
     */
    @Bean
    public TenantConfigChangeEventListener tenantConfigChangeEventListener() {
        return new TenantConfigChangeEventListener();
    }
}