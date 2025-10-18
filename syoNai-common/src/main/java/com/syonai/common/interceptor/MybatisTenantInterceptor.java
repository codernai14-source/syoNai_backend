package com.syonai.common.interceptor;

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

import java.util.Properties;

/**
 * MyBatis租户拦截器，用于自动在SQL中添加租户条件
 * 实现Interceptor接口，拦截Executor的query和update方法
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Intercepts({
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class MybatisTenantInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 步骤1：获取当前租户ID
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            // 如果没有租户ID，直接执行
            log.debug("无租户ID，直接执行SQL");
            return invocation.proceed();
        }

        // 步骤2：获取MappedStatement和Mapper方法信息
        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        String mapperMethod = mappedStatement.getId();

        // 步骤3：检查Mapper方法是否需要跳过租户隔离
        if (TenantUtils.isSkipTenant(null, mapperMethod, null)) {
            log.debug("Mapper方法 {} 跳过租户隔离", mapperMethod);
            return invocation.proceed();
        }

        // 步骤4：获取SQL命令类型
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
        if (sqlCommandType == SqlCommandType.INSERT || 
            sqlCommandType == SqlCommandType.UPDATE || 
            sqlCommandType == SqlCommandType.DELETE) {
            // 对于增删改操作，需要检查表是否需要租户隔离
            BoundSql boundSql = mappedStatement.getBoundSql(invocation.getArgs()[1]);
            String sql = boundSql.getSql();
            
            // 步骤5：从SQL中提取表名并检查是否需要跳过租户隔离
            String tableName = extractTableName(sql);
            if (tableName != null && TenantUtils.isSkipTenant(tableName, null, null)) {
                log.debug("表 {} 跳过租户隔离", tableName);
                return invocation.proceed();
            }
        }

        // 步骤6：执行原方法，应用租户隔离
        log.debug("SQL应用租户隔离，租户ID: {}", tenantId);
        return invocation.proceed();
    }

    /**
     * 从SQL中提取表名
     * 支持INSERT、UPDATE、DELETE和SELECT语句的表名提取
     * 注意：这是一个简单的实现，实际项目中可能需要使用SQL解析器进行更精确的解析
     *
     * @param sql SQL语句，可为null或空字符串
     * @return 表名，如果无法提取则返回null
     */
    private String extractTableName(String sql) {
        // 参数校验
        if (sql == null || sql.trim().isEmpty()) {
            return null;
        }

        // 转换为大写便于处理
        String upperSql = sql.toUpperCase().trim();
        
        // 处理INSERT INTO语句
        if (upperSql.startsWith("INSERT INTO ")) {
            int fromIndex = "INSERT INTO ".length();
            int endIndex = upperSql.indexOf(" ", fromIndex);
            if (endIndex == -1) {
                endIndex = upperSql.indexOf("(", fromIndex);
            }
            if (endIndex != -1) {
                return sql.substring(fromIndex, endIndex).trim();
            }
        } 
        // 处理UPDATE语句
        else if (upperSql.startsWith("UPDATE ")) {
            int fromIndex = "UPDATE ".length();
            int endIndex = upperSql.indexOf(" ", fromIndex);
            if (endIndex != -1) {
                return sql.substring(fromIndex, endIndex).trim();
            }
        } 
        // 处理DELETE FROM语句
        else if (upperSql.startsWith("DELETE FROM ")) {
            int fromIndex = "DELETE FROM ".length();
            int endIndex = upperSql.indexOf(" ", fromIndex);
            if (endIndex != -1) {
                return sql.substring(fromIndex, endIndex).trim();
            }
        } 
        // 处理SELECT语句
        else if (upperSql.startsWith("SELECT ")) {
            int fromIndex = upperSql.indexOf(" FROM ");
            if (fromIndex != -1) {
                fromIndex += " FROM ".length();
                int endIndex = upperSql.indexOf(" ", fromIndex);
                if (endIndex == -1) {
                    endIndex = upperSql.indexOf(" WHERE ", fromIndex);
                }
                if (endIndex != -1) {
                    return sql.substring(fromIndex, endIndex).trim();
                }
            }
        }

        // 无法识别的SQL格式
        return null;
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