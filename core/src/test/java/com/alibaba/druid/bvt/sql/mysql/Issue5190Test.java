package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5190Test {
    @Test
    public void mixed() {
        SQLSelectQueryBlock block = ((SQLSelectStatement) SQLUtils.parseSingleStatement(
            "select * from t where id = 2 and name = 'wenshao' or age > 10", DbType.mysql)).getSelect().getQueryBlock();
        assertTrue(block.removeCondition("name = 'wenshao'"));
        assertEquals(SQLUtils.toSQLExpr("id = 2 or age > 10", DbType.mysql), block.getWhere());
    }

    @Test
    public void grouped() {
        SQLSelectQueryBlock block = ((SQLSelectStatement) SQLUtils.parseSingleStatement(
            "select * from t where id = 2 and (x = 1 or y = 3)", DbType.mysql)).getSelect().getQueryBlock();
        assertTrue(block.removeCondition("x = 1"));
        assertEquals(SQLUtils.toSQLExpr("id = 2 and y = 3", DbType.mysql), block.getWhere());
    }

    @Test
    public void absent() {
        SQLSelectQueryBlock block = ((SQLSelectStatement) SQLUtils.parseSingleStatement(
            "select * from t where id = 2 or age > 10", DbType.mysql)).getSelect().getQueryBlock();
        assertFalse(block.removeCondition("a = 1"));
        assertEquals(SQLUtils.toSQLExpr("id = 2 or age > 10", DbType.mysql), block.getWhere());
    }

    @Test
    public void simple() {
        SQLSelectQueryBlock block = ((SQLSelectStatement) SQLUtils.parseSingleStatement(
            "select * from t where x = 1 and y = 3", DbType.mysql)).getSelect().getQueryBlock();
        assertTrue(block.removeCondition("x = 1"));
        assertEquals(SQLUtils.toSQLExpr("y = 3", DbType.mysql), block.getWhere());
    }
}
