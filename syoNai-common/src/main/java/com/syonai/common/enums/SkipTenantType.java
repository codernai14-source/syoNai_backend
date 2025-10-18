package com.syonai.common.enums;

/**
 * 跳过租户隔离类型枚举
 * 定义了租户隔离系统中可以跳过隔离的三种级别
 *
 * @author lyq
 * @since 2024-01-01
 */
public enum SkipTenantType {
    /**
     * 表级别
     * 表示整个表跳过租户隔离，适用于系统表、公共表等不需要租户隔离的场景
     */
    TABLE,
    
    /**
     * Mapper方法级别
     * 表示特定的Mapper方法跳过租户隔离，适用于某些特殊的查询方法
     */
    MAPPER,
    
    /**
     * Service方法级别
     * 表示特定的Service方法跳过租户隔离，适用于某些业务逻辑特殊的场景
     */
    SERVICE
}