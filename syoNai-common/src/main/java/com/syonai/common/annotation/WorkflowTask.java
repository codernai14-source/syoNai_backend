package com.syonai.common.annotation;

import java.lang.annotation.*;

/**
 * 工作流任务注解
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface WorkflowTask {
    /**
     * 任务定义键
     */
    String taskDefinitionKey() default "";

    /**
     * 流程定义键
     */
    String processDefinitionKey() default "";

    /**
     * 任务名称
     */
    String name() default "";

    /**
     * 任务描述
     */
    String description() default "";
}