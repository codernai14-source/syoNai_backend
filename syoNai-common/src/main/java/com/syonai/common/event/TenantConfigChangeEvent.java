package com.syonai.common.event;

import lombok.Getter;

/**
 * 租户配置变更事件
 * 当租户配置发生变更时发布此事件，触发缓存刷新
 *
 * @author lyq
 * @since 2025-10-17
 */
@Getter
public class TenantConfigChangeEvent {

    /**
     * 事件类型：新增
     */
    public static final String EVENT_TYPE_CREATE = "CREATE";
    
    /**
     * 事件类型：更新
     */
    public static final String EVENT_TYPE_UPDATE = "UPDATE";
    
    /**
     * 事件类型：删除
     */
    public static final String EVENT_TYPE_DELETE = "DELETE";
    
    /**
     * 事件类型：批量删除
     */
    public static final String EVENT_TYPE_BATCH_DELETE = "BATCH_DELETE";

    /**
     * 事件类型
     */
    private final String eventType;
    
    /**
     * 配置ID
     */
    private final Long configId;
    
    /**
     * 配置ID列表（批量删除时使用）
     */
    private final Long[] configIds;
    
    /**
     * 配置类型
     */
    private final String configType;
    
    /**
     * 配置值
     */
    private final String configValue;
    
    /**
     * 事件发生时间
     */
    private final long timestamp;

    /**
     * 构造函数（新增、更新、单个删除）
     *
     * @param eventType 事件类型
     * @param configId 配置ID
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public TenantConfigChangeEvent(String eventType, Long configId, String configType, String configValue) {
        this.eventType = eventType;
        this.configId = configId;
        this.configIds = null;
        this.configType = configType;
        this.configValue = configValue;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 构造函数（批量删除）
     *
     * @param eventType 事件类型
     * @param configIds 配置ID列表
     */
    public TenantConfigChangeEvent(String eventType, Long[] configIds) {
        this.eventType = eventType;
        this.configId = null;
        this.configIds = configIds;
        this.configType = null;
        this.configValue = null;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 是否为批量操作
     *
     * @return 是否为批量操作
     */
    public boolean isBatchOperation() {
        return EVENT_TYPE_BATCH_DELETE.equals(eventType) && configIds != null && configIds.length > 0;
    }

    @Override
    public String toString() {
        return "TenantConfigChangeEvent{" +
                "eventType='" + eventType + '\'' +
                ", configId=" + configId +
                ", configType='" + configType + '\'' +
                ", configValue='" + configValue + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}