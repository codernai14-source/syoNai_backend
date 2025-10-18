package com.syonai.common.utils;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class SqlParserUtils {

    private static final Logger log = LoggerFactory.getLogger(SqlParserUtils.class);

    /**
     * 从SQL中提取所有表名，支持复杂SQL结构（子查询、JOIN、CTE、集合操作）
     * @param sql SQL字符串
     * @return 表名集合
     */
    public static Set<String> extractTableNames(String sql) {
        Set<String> tableNames = new HashSet<>();
        try {
            tableNames.addAll(TablesNamesFinder.findTables(sql));
        } catch (JSQLParserException e) {
            log.error("SQL解析失败: {}, error: {}", sql, e.getMessage());
            // 根据文档优化异常处理，不抛出异常，执行原始SQL
        }
        return tableNames;
    }
}