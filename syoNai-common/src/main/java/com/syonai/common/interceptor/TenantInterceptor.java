package com.syonai.common.interceptor;

import com.syonai.common.utils.tenant.TenantContextHolder;
import com.syonai.common.utils.tenant.TenantUtils;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 租户拦截器，用于在Service方法执行前后处理租户上下文
 * 实现MethodInterceptor接口，通过检查@SkipTenant注解和TenantUtils工具类判断是否跳过租户隔离
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Component
public class TenantInterceptor implements MethodInterceptor {

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        // 获取目标方法信息
        Method method = invocation.getMethod();
        String methodName = method.getDeclaringClass().getName() + "." + method.getName();

        // 步骤1：检查方法注解是否需要跳过租户隔离
        boolean skipTenant = TenantUtils.isSkipTenant(method);
        if (skipTenant) {
            log.debug("方法 {} 跳过租户隔离（注解控制）", methodName);
            return invocation.proceed();
        }

        // 步骤2：获取当前租户ID
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            // 如果没有租户ID，直接执行
            log.debug("方法 {} 无租户ID，直接执行", methodName);
            return invocation.proceed();
        }

        // 步骤3：检查是否在跳过租户隔离的配置中
        if (TenantUtils.isSkipTenant(null, null, methodName)) {
            log.debug("方法 {} 跳过租户隔离（配置控制）", methodName);
            return invocation.proceed();
        }

        // 步骤4：执行方法，应用租户隔离
        log.debug("方法 {} 应用租户隔离，租户ID: {}", methodName, tenantId);
        return invocation.proceed();
    }
}