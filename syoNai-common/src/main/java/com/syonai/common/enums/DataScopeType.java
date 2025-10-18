package com.syonai.common.enums;

/**
 * 数据权限类型
 *
 * @author syoNai
 * @since 2024-01-01
 */
public enum DataScopeType {
    /**
     * 全部数据权限
     */
    ALL,

    /**
     * 自定义数据权限
     */
    CUSTOM,

    /**
     * 本部门数据权限
     */
    DEPT,

    /**
     * 本部门及以下数据权限
     */
    DEPT_AND_CHILD,

    /**
     * 仅本人数据权限
     */
    SELF
}