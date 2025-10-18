package com.syonai.common.annotation;

import com.syonai.common.enums.DataScopeType;

import java.lang.annotation.*;

/**
 * 数据权限注解
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {
    /**
     * 数据权限类型
     */
    DataScopeType value() default DataScopeType.ALL;

    /**
     * 部门表的别名
     */
    String deptAlias() default "";

    /**
     * 用户表的别名
     */
    String userAlias() default "";

    /**
     * 权限字段名
     */
    String permission() default "";
}