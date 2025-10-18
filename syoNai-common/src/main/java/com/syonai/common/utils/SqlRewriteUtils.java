package com.syonai.common.utils;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.insert.Insert;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.statement.update.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class SqlRewriteUtils {

    private static final Logger log = LoggerFactory.getLogger(SqlRewriteUtils.class);

    private static final String TENANT_ID_FIELD = "tenant_id";

    /**
     * 入口方法，根据SQL类型添加租户条件
     * @param sql 原始SQL
     * @param tenantId 租户ID
     * @return 重写后SQL
     */
    public static String addTenantCondition(String sql, Long tenantId) {
        try {
            Statement statement = CCJSqlParserUtil.parse(sql);
            if (statement instanceof Select) {
                processSelect((Select) statement, tenantId);
            } else if (statement instanceof Insert) {
                processInsert((Insert) statement, tenantId);
            } else if (statement instanceof Update) {
                processUpdate((Update) statement, tenantId);
            } else if (statement instanceof Delete) {
                processDelete((Delete) statement, tenantId);
            }
            return statement.toString();
        } catch (JSQLParserException e) {
            log.error("SQL重写失败: {}, error: {}", sql, e.getMessage());
            return sql; // 失败执行原始SQL
        }
    }

    private static void processSelect(Select select, Long tenantId) {
        // 处理WITH子句
        if (select.getWithItemsList() != null) {
            for (WithItem withItem : select.getWithItemsList()) {
                processWithItem(withItem, tenantId);
            }
        }

        // 处理主select
        select.accept(new SelectVisitorAdapter<Void>() {
            @Override
            public <S> Void visit(PlainSelect plainSelect, S context) {
                addTenantConditionsToWhere(plainSelect, tenantId);
                // 处理子查询（使用ParenthesedSelect替换SubSelect）
                if (plainSelect.getFromItem() instanceof ParenthesedSelect) {
                    processSelect(((ParenthesedSelect) plainSelect.getFromItem()).getSelect(), tenantId);
                }
                if (plainSelect.getJoins() != null) {
                    for (Join join : plainSelect.getJoins()) {
                        if (join.getFromItem() instanceof ParenthesedSelect) {
                            processSelect(((ParenthesedSelect) join.getFromItem()).getSelect(), tenantId);
                        }
                    }
                }
                return null;
            }

            @Override
            public <S> Void visit(SetOperationList setOpList, S context) {
                for (int i = 0; i < setOpList.getOperations().size() + 1; i++) {  // select数量为 operations.size() + 1
                    Select selectItem = setOpList.getSelect(i);
                    processSelect(selectItem, tenantId); // 递归
                }
                return null;
            }

            @Override
            public <S> Void visit(Values values, S context) {
                // Values通常不需要租户隔离，除非作为子查询
                return null;
            }
        }, null);
    }

    private static void processWithItem(WithItem withItem, Long tenantId) {
        // 在5.3中，直接使用getSelect()（无反射）
        Select select = withItem.getSelect();
        if (select != null) {
            processSelect(select, tenantId);
        } else {
            log.warn("WithItem无Select，跳过租户隔离");
        }
    }

    private static void addTenantConditionsToWhere(PlainSelect plainSelect, Long tenantId) {
        List<Table> tables = collectTablesFromPlainSelect(plainSelect);
        Expression where = plainSelect.getWhere();
        for (Table table : tables) {
            Expression tenantCondition = buildTenantCondition(table, tenantId);
            if (where == null) {
                where = tenantCondition;
            } else {
                where = new AndExpression(where, tenantCondition);
            }
        }
        plainSelect.setWhere(where);
    }

    private static List<Table> collectTablesFromPlainSelect(PlainSelect plainSelect) {
        List<Table> tables = new ArrayList<>();
        collectTablesFromFromItem(plainSelect.getFromItem(), tables);
        if (plainSelect.getJoins() != null) {
            for (Join join : plainSelect.getJoins()) {
                collectTablesFromFromItem(join.getFromItem(), tables);
            }
        }
        return tables;
    }

    private static void collectTablesFromFromItem(FromItem fromItem, List<Table> tables) {
        if (fromItem instanceof Table) {
            tables.add((Table) fromItem);
        } else if (fromItem instanceof ParenthesedFromItem) {
            ParenthesedFromItem parenthesed = (ParenthesedFromItem) fromItem;
            collectTablesFromFromItem(parenthesed.getFromItem(), tables);
            if (parenthesed.getJoins() != null) {
                for (Join join : parenthesed.getJoins()) {
                    collectTablesFromFromItem(join.getFromItem(), tables);
                }
            }
        }
        // 注意：如果FromItem是ParenthesedSelect，不在这里添加表，因为已递归processSelect
    }

    private static void processInsert(Insert insert, Long tenantId) {
        // 添加tenant_id列和值
        insert.addColumns(new Column(TENANT_ID_FIELD));
        Select select = insert.getSelect();
        if (select instanceof Values) {
            Values values = (Values) select;
            for (Expression expressionListItem : values.getExpressions()) {
                @SuppressWarnings("unchecked")
                ExpressionList<Expression> expressionList = (ExpressionList<Expression>) expressionListItem;
                expressionList.add(new LongValue(tenantId));
            }
        }
        // 处理其他类型如select insert
        if (select != null) {
            processSelect(select, tenantId);
        }
    }

    private static void processUpdate(Update update, Long tenantId) {
        List<Table> tables = new ArrayList<>();
        if (update.getTable() != null) {
            tables.add(update.getTable());
        }
        if (update.getFromItem() != null) {
            collectTablesFromFromItem(update.getFromItem(), tables);
        }

        Expression where = update.getWhere();
        for (Table table : tables) {
            Expression tenantCondition = buildTenantCondition(table, tenantId);
            if (where == null) {
                where = tenantCondition;
            } else {
                where = new AndExpression(where, tenantCondition);
            }
        }
        update.setWhere(where);
    }

    private static void processDelete(Delete delete, Long tenantId) {
        List<Table> tables = new ArrayList<>();
        if (delete.getTable() != null) {
            tables.add(delete.getTable());
        }
        if (delete.getUsingList() != null) {
            for (FromItem item : delete.getUsingList()) {
                collectTablesFromFromItem(item, tables);
            }
        }

        Expression where = delete.getWhere();
        for (Table table : tables) {
            Expression tenantCondition = buildTenantCondition(table, tenantId);
            if (where == null) {
                where = tenantCondition;
            } else {
                where = new AndExpression(where, tenantCondition);
            }
        }
        delete.setWhere(where);
    }

    private static Expression buildTenantCondition(Table table, Long tenantId) {
        EqualsTo equalsTo = new EqualsTo();
        equalsTo.setLeftExpression(new Column(table, TENANT_ID_FIELD));
        equalsTo.setRightExpression(new LongValue(tenantId));
        return equalsTo;
    }
}