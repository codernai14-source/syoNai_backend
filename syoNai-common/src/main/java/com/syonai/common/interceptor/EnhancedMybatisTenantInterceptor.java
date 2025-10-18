package com.syonai.common.interceptor;

import com.syonai.common.utils.SqlParserUtils;
import com.syonai.common.utils.SqlRewriteUtils;
import com.syonai.common.utils.tenant.TenantContextHolder;
import com.syonai.common.utils.tenant.TenantUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 增强版MyBatis租户拦截器，支持连表查询和子查询的租户隔离
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Intercepts({
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class EnhancedMybatisTenantInterceptor implements Interceptor {

    /**
     * 需要租户隔离的表缓存
     */
    private static final Set<String> TENANT_TABLES_CACHE = ConcurrentHashMap.newKeySet();

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 获取当前租户ID
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            // 如果没有租户ID，直接执行
            return invocation.proceed();
        }

        // 获取MappedStatement
        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        String mapperMethod = mappedStatement.getId();

        // 检查是否需要跳过租户隔离
        if (TenantUtils.isSkipTenant(null, mapperMethod, null)) {
            log.debug("Mapper方法 {} 跳过租户隔离", mapperMethod);
            return invocation.proceed();
        }

        // 获取SQL命令类型
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
        
        // 获取参数对象
        Object parameterObject = invocation.getArgs()[1];
        
        // 获取BoundSql
        BoundSql boundSql = mappedStatement.getBoundSql(parameterObject);
        String originalSql = boundSql.getSql();
        
        // 解析SQL，提取所有涉及的表名
        Set<String> tableNames = SqlParserUtils.extractTableNames(originalSql);
        
        // 检查是否有表需要租户隔离
        boolean hasTenantTable = false;
        for (String tableName : tableNames) {
            if (isTenantTable(tableName)) {
                hasTenantTable = true;
                break;
            }
        }
        
        // 如果没有需要租户隔离的表，直接执行
        if (!hasTenantTable) {
            return invocation.proceed();
        }
        
        // 重写SQL，添加租户条件
        String rewrittenSql = SqlRewriteUtils.addTenantCondition(originalSql, tenantId);
        
        // 如果SQL被重写，更新BoundSql
        if (!originalSql.equals(rewrittenSql)) {
            log.debug("租户隔离SQL重写: \n原始SQL: {}\n重写后SQL: {}", originalSql, rewrittenSql);
            
            // 使用反射更新BoundSql中的sql字段
            try {
                java.lang.reflect.Field field = boundSql.getClass().getDeclaredField("sql");
                field.setAccessible(true);
                field.set(boundSql, rewrittenSql);
            } catch (Exception e) {
                log.error("更新BoundSql的SQL失败", e);
                return invocation.proceed();
            }
        }
        
        // 执行原方法
        return invocation.proceed();
    }

    /**
     * 判断表是否需要租户隔离
     *
     * @param tableName 表名
     * @return 是否需要租户隔离
     */
    private boolean isTenantTable(String tableName) {
        // 检查表是否在跳过租户隔离的配置中
        if (TenantUtils.isSkipTenant(tableName, null, null)) {
            return false;
        }
        
        // 检查表是否在需要租户隔离的缓存中
        return TENANT_TABLES_CACHE.contains(tableName);
    }

    /**
     * 添加需要租户隔离的表
     *
     * @param tableName 表名
     */
    public static void addTenantTable(String tableName) {
        if (tableName != null && !tableName.trim().isEmpty()) {
            TENANT_TABLES_CACHE.add(tableName);
        }
    }

    /**
     * 移除需要租户隔离的表
     *
     * @param tableName 表名
     */
    public static void removeTenantTable(String tableName) {
        if (tableName != null) {
            TENANT_TABLES_CACHE.remove(tableName);
        }
    }

    /**
     * 清空需要租户隔离的表缓存
     */
    public static void clearTenantTableCache() {
        TENANT_TABLES_CACHE.clear();
    }

    /**
     * 获取所有需要租户隔离的表
     *
     * @return 表名集合
     */
    public static Set<String> getTenantTables() {
        return Set.copyOf(TENANT_TABLES_CACHE);
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可以在这里设置一些属性
    }
}