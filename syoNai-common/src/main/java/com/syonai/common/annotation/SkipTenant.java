package com.syonai.common.annotation;

import com.syonai.common.enums.SkipTenantType;

import java.lang.annotation.*;

/**
 * 跳过租户隔离注解
 *
 * @author lyq
 * @since 2024-01-01
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SkipTenant {
    /**
     * 跳过租户隔离的类型
     */
    SkipTenantType value() default SkipTenantType.SERVICE;
    
    /**
     * 表名（当type为TABLE时使用）
     */
    String tableName() default "";
    
    /**
     * Mapper方法全限定名（当type为MAPPER时使用）
     */
    String mapperMethod() default "";
    
    /**
     * 描述
     */
    String description() default "";
}