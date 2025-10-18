package com.syonai.common.utils.tenant;

import com.syonai.common.core.domain.TenantContext;

/**
 * 租户上下文持有者
 * 使用ThreadLocal存储当前线程的租户上下文信息
 *
 * @author lyq
 * @since 2025-10-17
 */
public class TenantContextHolder {
    
    private static final ThreadLocal<TenantContext> CONTEXT_HOLDER = new ThreadLocal<>();
    
    /**
     * 设置租户上下文
     * 将租户上下文信息存储到当前线程的ThreadLocal中
     *
     * @param tenantContext 租户上下文，可为null
     */
    public static void setContext(TenantContext tenantContext) {
        CONTEXT_HOLDER.set(tenantContext);
    }
    
    /**
     * 获取租户上下文
     * 从当前线程的ThreadLocal中获取租户上下文信息
     *
     * @return 租户上下文，可能为null
     */
    public static TenantContext getContext() {
        return CONTEXT_HOLDER.get();
    }
    
    /**
     * 获取租户ID
     * 从当前线程的租户上下文中提取租户ID
     *
     * @return 租户ID，如果上下文不存在或租户ID为null则返回null
     */
    public static Long getTenantId() {
        TenantContext context = getContext();
        return context != null ? context.getTenantId() : null;
    }
    
    /**
     * 设置租户ID
     * 如果当前线程没有租户上下文，则创建一个新的上下文
     *
     * @param tenantId 租户ID，可为null
     */
    public static void setTenantId(Long tenantId) {
        TenantContext context = getContext();
        if (context == null) {
            // 创建新的租户上下文
            context = new TenantContext();
            setContext(context);
        }
        context.setTenantId(tenantId);
    }
    
    /**
     * 是否跳过租户隔离
     * 检查当前线程的租户上下文中是否设置了跳过租户隔离
     *
     * @return true表示跳过租户隔离，false表示不跳过，如果上下文不存在则返回false
     */
    public static Boolean isSkipTenant() {
        TenantContext context = getContext();
        return context != null && Boolean.TRUE.equals(context.getSkipTenant());
    }
    
    /**
     * 设置跳过租户隔离
     * 如果当前线程没有租户上下文，则创建一个新的上下文
     *
     * @param skipTenant 是否跳过租户隔离，true表示跳过，false表示不跳过，可为null
     */
    public static void setSkipTenant(Boolean skipTenant) {
        TenantContext context = getContext();
        if (context == null) {
            // 创建新的租户上下文
            context = new TenantContext();
            setContext(context);
        }
        context.setSkipTenant(skipTenant);
    }
    
    /**
     * 清除租户上下文
     * 从当前线程的ThreadLocal中移除租户上下文，防止内存泄漏
     * 建议在请求处理完成后调用此方法
     */
    public static void clear() {
        CONTEXT_HOLDER.remove();
    }
}