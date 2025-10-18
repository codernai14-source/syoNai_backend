package com.syonai.common.annotation;

/**
 * 限流类型枚举
 *
 * @author syoNai
 * @since 2024-01-01
 */
public enum LimitType {
    /**
     * 默认策略全局限流
     */
    DEFAULT,

    /**
     * 根据请求者IP进行限流
     */
    IP,

    /**
     * 自定义key
     */
    CUSTOM
}