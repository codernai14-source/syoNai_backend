package com.syonai.common.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 租户上下文
 * 用于存储当前线程的租户ID和跳过租户隔离标识
 * 该类通常与TenantContextHolder配合使用，通过ThreadLocal实现线程隔离
 *
 * @author lyq
 * @since 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenantContext {
    
    /**
     * 租户ID
     * 用于标识当前操作的租户，在多租户系统中用于数据隔离
     */
    private Long tenantId;
    
    /**
     * 是否跳过租户隔离
     * true表示跳过租户隔离，false表示不跳过
     * 当某些操作需要跨租户访问或系统级操作时，可以设置此标识为true
     */
    private Boolean skipTenant;
    
    /**
     * 构造函数
     * 创建一个指定租户ID的上下文，默认不跳过租户隔离
     *
     * @param tenantId 租户ID
     */
    public TenantContext(Long tenantId) {
        this.tenantId = tenantId;
        this.skipTenant = false;
    }
}