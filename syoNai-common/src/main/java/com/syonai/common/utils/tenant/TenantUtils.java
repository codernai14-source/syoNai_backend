package com.syonai.common.utils.tenant;

import com.syonai.common.annotation.SkipTenant;
import com.syonai.common.core.domain.TenantContext;
import com.syonai.common.enums.SkipTenantType;
import com.syonai.common.utils.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户工具类，提供租户隔离相关的工具方法
 * 支持内存缓存和Redis缓存两种模式，支持表级别、Mapper级别和Service级别的租户隔离控制
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Component
public class TenantUtils {

    @Autowired(required = false)
    private TenantRedisCacheUtils tenantRedisCacheUtils;

    /**
     * 租户ID字段名
     */
    public static final String TENANT_ID_FIELD = "tenant_id";

    /**
     * 租户跳过配置缓存（内存缓存，作为Redis缓存的备用）
     */
    private static final Set<String> SKIP_TENANT_CACHE = ConcurrentHashMap.newKeySet();

    /**
     * 需要租户隔离的表缓存（内存缓存，作为Redis缓存的备用）
     */
    private static final Set<String> TENANT_TABLE_CACHE = ConcurrentHashMap.newKeySet();

    /**
     * 判断是否跳过租户隔离
     * 检查顺序：1.当前线程上下文 2.表级别配置 3.Mapper方法级别配置 4.Service方法级别配置
     * 使用内存缓存和Redis缓存双重检查机制，提高性能
     *
     * @param tableName 表名，可为null
     * @param mapperMethod Mapper方法全限定名，可为null
     * @param serviceMethod Service方法全限定名，可为null
     * @return 是否跳过租户隔离
     */
    public static boolean isSkipTenant(String tableName, String mapperMethod, String serviceMethod) {
        // 1. 检查当前线程上下文是否设置了跳过租户隔离
        if (TenantContextHolder.isSkipTenant()) {
            return true;
        }

        // 2. 检查表级别配置
        if (tableName != null) {
            // 首先检查内存缓存，提高查询速度
            if (SKIP_TENANT_CACHE.contains("TABLE:" + tableName)) {
                return true;
            }
            // 然后检查Redis缓存，确保数据一致性
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null && redisCacheUtils.isSkipTenantConfig(SkipTenantType.TABLE.name(), tableName)) {
                    // 将Redis中的数据同步到内存缓存
                    SKIP_TENANT_CACHE.add("TABLE:" + tableName);
                    return true;
                }
            } catch (Exception e) {
                log.warn("检查Redis缓存失败，使用内存缓存: {}", e.getMessage());
            }
        }

        // 3. 检查Mapper方法级别配置
        if (mapperMethod != null) {
            if (SKIP_TENANT_CACHE.contains("MAPPER:" + mapperMethod)) {
                return true;
            }
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null && redisCacheUtils.isSkipTenantConfig(SkipTenantType.MAPPER.name(), mapperMethod)) {
                    SKIP_TENANT_CACHE.add("MAPPER:" + mapperMethod);
                    return true;
                }
            } catch (Exception e) {
                log.warn("检查Redis缓存失败，使用内存缓存: {}", e.getMessage());
            }
        }

        // 4. 检查Service方法级别配置
        if (serviceMethod != null) {
            if (SKIP_TENANT_CACHE.contains("SERVICE:" + serviceMethod)) {
                return true;
            }
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null && redisCacheUtils.isSkipTenantConfig(SkipTenantType.SERVICE.name(), serviceMethod)) {
                    SKIP_TENANT_CACHE.add("SERVICE:" + serviceMethod);
                    return true;
                }
            } catch (Exception e) {
                log.warn("检查Redis缓存失败，使用内存缓存: {}", e.getMessage());
            }
        }

        return false;
    }

    /**
     * 判断方法是否需要跳过租户隔离
     *
     * @param method 方法对象
     * @return 是否跳过租户隔离
     */
    public static boolean isSkipTenant(Method method) {
        if (method == null) {
            return false;
        }

        // 检查方法上的注解
        SkipTenant skipTenant = method.getAnnotation(SkipTenant.class);
        if (skipTenant != null) {
            return true;
        }

        // 检查类上的注解
        skipTenant = method.getDeclaringClass().getAnnotation(SkipTenant.class);
        return skipTenant != null;
    }

    /**
     * 添加跳过租户隔离配置
     *
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public static void addSkipTenantConfig(String configType, String configValue) {
        if (configType != null && configValue != null) {
            SKIP_TENANT_CACHE.add(configType + ":" + configValue);
            
            // 添加到Redis缓存
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null) {
                    redisCacheUtils.addSkipTenantConfig(configType, configValue);
                }
            } catch (Exception e) {
                log.warn("添加到Redis缓存失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 移除跳过租户隔离配置
     *
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public static void removeSkipTenantConfig(String configType, String configValue) {
        if (configType != null && configValue != null) {
            SKIP_TENANT_CACHE.remove(configType + ":" + configValue);
            
            // 从Redis缓存移除
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null) {
                    redisCacheUtils.removeSkipTenantConfig(configType, configValue);
                }
            } catch (Exception e) {
                log.warn("从Redis缓存移除失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 清空跳过租户隔离配置缓存
     */
    public static void clearSkipTenantCache() {
        SKIP_TENANT_CACHE.clear();
    }

    /**
     * 在指定租户上下文中执行操作
     * 执行前保存当前上下文，执行后恢复原上下文，确保上下文隔离
     *
     * @param tenantId 租户ID，可为null
     * @param skipTenant 是否跳过租户隔离，可为null
     * @param runnable 要执行的操作
     */
    public static void executeInTenantContext(Long tenantId, Boolean skipTenant, Runnable runnable) {
        // 保存当前租户上下文，用于执行后恢复
        TenantContext originalContext = TenantContextHolder.getContext();
        try {
            // 设置新的租户上下文
            TenantContextHolder.setContext(new TenantContext(tenantId, skipTenant));
            // 执行操作
            runnable.run();
        } finally {
            // 恢复原始租户上下文
            if (originalContext != null) {
                TenantContextHolder.setContext(originalContext);
            } else {
                // 如果原始上下文为null，则清除上下文
                TenantContextHolder.clear();
            }
        }
    }

    /**
     * 在指定租户上下文中执行操作并返回结果
     * 执行前保存当前上下文，执行后恢复原上下文，确保上下文隔离
     * 异常处理：将检查异常转换为运行时异常
     *
     * @param tenantId 租户ID，可为null
     * @param skipTenant 是否跳过租户隔离，可为null
     * @param callable 要执行的操作，可返回结果
     * @param <T> 返回值类型
     * @return 执行结果
     * @throws RuntimeException 如果执行过程中发生异常
     */
    public static <T> T executeInTenantContext(Long tenantId, Boolean skipTenant, java.util.concurrent.Callable<T> callable) {
        // 保存当前租户上下文，用于执行后恢复
        TenantContext originalContext = TenantContextHolder.getContext();
        try {
            // 设置新的租户上下文
            TenantContextHolder.setContext(new TenantContext(tenantId, skipTenant));
            // 执行操作并返回结果
            return callable.call();
        } catch (Exception e) {
            // 将检查异常转换为运行时异常
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("执行租户上下文操作失败", e);
        } finally {
            // 恢复原始租户上下文
            if (originalContext != null) {
                TenantContextHolder.setContext(originalContext);
            } else {
                // 如果原始上下文为null，则清除上下文
                TenantContextHolder.clear();
            }
        }
    }
    
    /**
     * 刷新租户配置和租户表缓存
     * 从数据库加载最新的租户配置和租户表信息，并同步到内存缓存和Redis缓存
     * 执行流程：
     * 1. 清空内存缓存中的跳过租户配置和租户表缓存
     * 2. 清空拦截器中的租户表缓存
     * 3. 从服务层重新加载配置到Redis缓存
     */
    public static void refreshTenantCache() {
        // 步骤1：清空现有内存缓存
        clearSkipTenantCache();
        TENANT_TABLE_CACHE.clear();
        com.syonai.common.interceptor.EnhancedMybatisTenantInterceptor.clearTenantTableCache();
        
        // 步骤2：刷新Redis缓存
        try {
            TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
            if (redisCacheUtils != null) {
                // 重新加载表到Redis - 使用固定的表列表
                java.util.List<String> tableList = java.util.Arrays.asList(
                    "at_user", "at_role", "at_menu", "at_dept", "at_post",
                    "at_user_role", "at_role_menu", "at_user_post", "at_dept_post"
                );
                redisCacheUtils.loadTenantTables(tableList);
                
                // 清空Redis中的租户配置缓存，等待下次访问时重新加载
                redisCacheUtils.clearSkipTenantConfigs();
            }
        } catch (Exception e) {
            log.error("刷新Redis缓存失败", e);
        }
        
        log.info("租户配置和租户表缓存已清空，等待重新加载");
    }
    
    /**
     * 添加需要租户隔离的表
     *
     * @param tableName 表名
     */
    public static void addTenantTable(String tableName) {
        if (tableName != null && !tableName.trim().isEmpty()) {
            TENANT_TABLE_CACHE.add(tableName);
            com.syonai.common.interceptor.EnhancedMybatisTenantInterceptor.addTenantTable(tableName);
            
            // 添加到Redis缓存
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null) {
                    redisCacheUtils.addTenantTable(tableName);
                }
            } catch (Exception e) {
                log.warn("添加到Redis缓存失败: {}", e.getMessage());
            }
        }
        log.debug("添加租户表: {}", tableName);
    }
    
    /**
     * 移除需要租户隔离的表
     *
     * @param tableName 表名
     */
    public static void removeTenantTable(String tableName) {
        if (tableName != null) {
            TENANT_TABLE_CACHE.remove(tableName);
            com.syonai.common.interceptor.EnhancedMybatisTenantInterceptor.removeTenantTable(tableName);
            
            // 从Redis缓存移除
            try {
                TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
                if (redisCacheUtils != null) {
                    redisCacheUtils.removeTenantTable(tableName);
                }
            } catch (Exception e) {
                log.warn("从Redis缓存移除失败: {}", e.getMessage());
            }
        }
        log.debug("移除租户表: {}", tableName);
    }
    
    /**
     * 获取所有需要租户隔离的表
     * 合并内存缓存、Redis缓存和拦截器中的表信息，确保数据完整性
     * 数据来源：
     * 1. 内存缓存中的表信息
     * 2. Redis缓存中的表信息
     * 3. 拦截器中的表信息
     * 
     * @return 表名集合，包含所有需要租户隔离的表
     */
    public static java.util.Set<String> getTenantTables() {
        // 创建结果集，初始化为内存缓存中的表
        java.util.Set<String> result = new java.util.HashSet<>(TENANT_TABLE_CACHE);
        
        // 从Redis缓存获取表信息并合并
        try {
            TenantRedisCacheUtils redisCacheUtils = SpringContextHolder.getBean(TenantRedisCacheUtils.class);
            if (redisCacheUtils != null) {
                java.util.Set<String> redisTables = redisCacheUtils.getAllTenantTables();
                result.addAll(redisTables);
                
                // 同步到内存缓存，保持数据一致性
                TENANT_TABLE_CACHE.addAll(redisTables);
            }
        } catch (Exception e) {
            log.warn("从Redis缓存获取失败: {}", e.getMessage());
        }
        
        // 合并拦截器中的表信息
        result.addAll(com.syonai.common.interceptor.EnhancedMybatisTenantInterceptor.getTenantTables());
        
        return result;
    }
}