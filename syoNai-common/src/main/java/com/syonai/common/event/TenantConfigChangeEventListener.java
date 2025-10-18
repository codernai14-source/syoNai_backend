package com.syonai.common.event;

import com.syonai.common.utils.tenant.TenantRedisCacheUtils;
import com.syonai.common.utils.tenant.TenantUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 租户配置变更事件监听器
 * 监听租户配置变更事件，自动刷新缓存
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Component
public class TenantConfigChangeEventListener implements ApplicationContextAware {

    @Autowired(required = false)
    private TenantRedisCacheUtils tenantRedisCacheUtils;
    
    private ApplicationContext applicationContext;
    
    /**
     * 设置Spring应用上下文
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 监听租户配置变更事件，异步刷新缓存
     *
     * @param event 租户配置变更事件
     */
    @EventListener
    @Async
    public void handleTenantConfigChangeEvent(TenantConfigChangeEvent event) {
        log.info("接收到租户配置变更事件: {}", event);
        
        try {
            // 刷新内存缓存
            TenantUtils.refreshTenantCache();
            
            // 刷新Redis缓存
            if (tenantRedisCacheUtils != null) {
                // 清空所有缓存
                tenantRedisCacheUtils.clearAll();
                
                // 重新加载配置
                refreshRedisCache();
                
                log.info("Redis租户缓存刷新成功");
            }
            
            log.info("租户配置变更事件处理完成: {}", event);
        } catch (Exception e) {
            log.error("处理租户配置变更事件失败: {}", event, e);
        }
    }

    /**
     * 刷新Redis缓存
     */
    @SuppressWarnings("unchecked")
    private void refreshRedisCache() {
        try {
            // 获取租户配置服务
            Object tenantConfigService = null;
            try {
                tenantConfigService = applicationContext.getBean("atTenantConfigServiceImpl");
            } catch (Exception e) {
                log.warn("获取租户配置服务失败，尝试通过Feign客户端获取", e);
                
                // 尝试通过Feign客户端获取
                try {
                    Object remoteTenantConfigService = applicationContext.getBean("remoteTenantConfigService");
                    
                    if (remoteTenantConfigService != null) {
                        // 通过反射调用方法
                        java.lang.reflect.Method method = remoteTenantConfigService.getClass()
                            .getMethod("getSkipTenantConfigs");
                        Object configList = method.invoke(remoteTenantConfigService);
                        
                        if (configList instanceof java.util.List) {
                            tenantRedisCacheUtils.loadTenantConfigs((java.util.List<?>) configList);
                        }
                        
                        method = remoteTenantConfigService.getClass()
                            .getMethod("getTenantTables");
                        Object tableList = method.invoke(remoteTenantConfigService);
                        
                        if (tableList instanceof java.util.List) {
                            tenantRedisCacheUtils.loadTenantTables((java.util.List<String>) tableList);
                        }
                    }
                } catch (Exception ex) {
                    log.error("通过Feign客户端获取租户配置失败", ex);
                }
                
                return;
            }
            
            if (tenantConfigService != null) {
                // 通过反射调用方法
                java.lang.reflect.Method method = tenantConfigService.getClass()
                    .getMethod("selectEnabledConfigs");
                Object configList = method.invoke(tenantConfigService);
                
                if (configList instanceof java.util.List) {
                    tenantRedisCacheUtils.loadTenantConfigs((java.util.List<?>) configList);
                }
                
                // 使用固定的表列表
                java.util.List<String> tableList = java.util.Arrays.asList(
                    "at_user", "at_role", "at_menu", "at_dept", "at_post",
                    "at_user_role", "at_role_menu", "at_user_post", "at_dept_post"
                );
                tenantRedisCacheUtils.loadTenantTables(tableList);
            }
        } catch (Exception e) {
            log.error("刷新Redis缓存失败", e);
        }
    }
}