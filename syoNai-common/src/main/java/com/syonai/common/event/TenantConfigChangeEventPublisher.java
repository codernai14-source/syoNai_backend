package com.syonai.common.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.EventListener;
import java.util.EventListenerProxy;

/**
 * 租户配置变更事件发布工具类
 * 用于发布租户配置变更事件
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Component
public class TenantConfigChangeEventPublisher  {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * 发布新增配置事件
     *
     * @param configId 配置ID
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public void publishCreateEvent(Long configId, String configType, String configValue) {
        TenantConfigChangeEvent event = new TenantConfigChangeEvent(
            TenantConfigChangeEvent.EVENT_TYPE_CREATE, configId, configType, configValue);
        publishEvent(event);
    }

    /**
     * 发布更新配置事件
     *
     * @param configId 配置ID
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public void publishUpdateEvent(Long configId, String configType, String configValue) {
        TenantConfigChangeEvent event = new TenantConfigChangeEvent(
            TenantConfigChangeEvent.EVENT_TYPE_UPDATE, configId, configType, configValue);
        publishEvent(event);
    }

    /**
     * 发布删除配置事件
     *
     * @param configId 配置ID
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public void publishDeleteEvent(Long configId, String configType, String configValue) {
        TenantConfigChangeEvent event = new TenantConfigChangeEvent(
            TenantConfigChangeEvent.EVENT_TYPE_DELETE, configId, configType, configValue);
        publishEvent(event);
    }

    /**
     * 发布批量删除配置事件
     *
     * @param configIds 配置ID列表
     */
    public void publishBatchDeleteEvent(Long[] configIds) {
        TenantConfigChangeEvent event = new TenantConfigChangeEvent(
            TenantConfigChangeEvent.EVENT_TYPE_BATCH_DELETE, configIds);
        publishEvent(event);
    }

    /**
     * 发布事件
     *
     * @param event 事件
     */
    private void publishEvent(TenantConfigChangeEvent event) {
        try {
            eventPublisher.publishEvent(event);
            log.debug("发布租户配置变更事件: {}", event);
        } catch (Exception e) {
            log.error("发布租户配置变更事件失败: {}", event, e);
        }
    }
}