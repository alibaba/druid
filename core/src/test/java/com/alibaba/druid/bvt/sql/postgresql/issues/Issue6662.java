package com.alibaba.druid.bvt.sql.postgresql.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLListExpr;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectGroupByClause;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.parser.ParserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Issue6662 {
    @ParameterizedTest
    @CsvSource({"postgresql, ROLLUP", "postgresql, CUBE", "odps, ROLLUP", "odps, CUBE"})
    public void leadingGroupingFunction(DbType dbType, String name) {
        String sql = "SELECT count(*) FROM t GROUP BY " + name + "(a, b), c";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(sql, dbType);
        SQLSelectGroupByClause groupBy = stmt.getSelect().getQueryBlock().getGroupBy();
        assertFalse(groupBy.isWithRollUp());
        assertFalse(groupBy.isWithCube());
        assertFalse(groupBy.isParen());
        assertEquals(2, groupBy.getItems().size());

        SQLMethodInvokeExpr function = assertInstanceOf(SQLMethodInvokeExpr.class, groupBy.getItems().get(0));
        assertEquals(name, function.getMethodName());
        assertSame(groupBy, function.getParent());
        assertEquals(2, function.getArguments().size());
        assertSame(function, function.getArgument(0).getParent());
        assertSame(function, function.getArgument(1).getParent());
        assertSame(groupBy, groupBy.getItems().get(1).getParent());

        String separator = dbType == DbType.odps ? ",\n\t" : ", ";
        String expected = "SELECT count(*)\nFROM t\nGROUP BY " + name + "(a, b)" + separator + "c";
        assertEquals(expected, stmt.toString());
        assertEquals(groupBy, ((SQLSelectStatement) SQLUtils.parseSingleStatement(expected, dbType))
                .getSelect().getQueryBlock().getGroupBy());
    }

    @ParameterizedTest
    @CsvSource({"CUBE, rollup", "ROLLUP, cube"})
    public void groupingKeywordAsColumn(String function, String column) {
        String groupBy = function + "(" + column + "), b";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(
                "SELECT count(*) FROM t GROUP BY " + groupBy, DbType.postgresql);
        SQLMethodInvokeExpr call = assertInstanceOf(SQLMethodInvokeExpr.class,
                stmt.getSelect().getQueryBlock().getGroupBy().getItems().get(0));
        assertEquals(column, assertInstanceOf(SQLIdentifierExpr.class, call.getArgument(0)).getName());
        assertEquals("SELECT count(*)\nFROM t\nGROUP BY " + groupBy, stmt.toString());
    }

    @Test
    public void emptyGroupingSetBetweenFunctions() {
        String sql = "SELECT count(*) FROM t GROUP BY CUBE(a), (), ROLLUP((b, c), d)";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(sql, DbType.postgresql);
        SQLSelectGroupByClause groupBy = stmt.getSelect().getQueryBlock().getGroupBy();
        SQLListExpr empty = assertInstanceOf(SQLListExpr.class, groupBy.getItems().get(1));
        assertTrue(empty.getItems().isEmpty());
        assertSame(groupBy, empty.getParent());
        assertEquals("SELECT count(*)\nFROM t\nGROUP BY CUBE(a), (), ROLLUP((b, c), d)", stmt.toString());
    }

    @Test
    public void preserveCommentOnGroupingFunction() {
        String sql = "SELECT count(*) FROM t GROUP BY CUBE(a) /* totals */, b";
        assertEquals("SELECT count(*)\nFROM t\nGROUP BY CUBE(a) /* totals */\n\t, b",
                SQLUtils.parseSingleStatement(sql, DbType.postgresql, true).toString());
    }

    @ParameterizedTest
    @CsvSource({"postgresql, ROLLUP", "postgresql, CUBE", "odps, ROLLUP", "odps, CUBE"})
    public void standaloneGroupingFunction(DbType dbType, String name) {
        String sql = "SELECT count(*) FROM t GROUP BY " + name + "(a, b)";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(sql, dbType);
        SQLSelectGroupByClause groupBy = stmt.getSelect().getQueryBlock().getGroupBy();
        assertTrue(groupBy.isParen());
        assertEquals("ROLLUP".equals(name), groupBy.isWithRollUp());
        assertEquals("CUBE".equals(name), groupBy.isWithCube());
        assertEquals(2, groupBy.getItems().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "SELECT 1 FROM t GROUP BY ROLLUP(a) b",
            "SELECT 1 FROM t GROUP BY ROLLUP(a, b",
            "SELECT 1 FROM t GROUP BY ROLLUP(a),",
            "SELECT 1 FROM t GROUP BY CUBE(a),;",
            "SELECT 1 FROM t GROUP BY CUBE(a), ROLLUP(b,)",
            "SELECT 1 FROM t GROUP BY CUBE(a), b grouping(c)",
            "SELECT * FROM (SELECT 1 FROM t GROUP BY CUBE(a),) s"
    })
    public void rejectMissingSeparatorOrItem(String sql) {
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement(sql, DbType.postgresql));
    }

    @Test
    public void mysqlKeepsExistingSyntax() {
        assertThrows(ParserException.class, () ->
                SQLUtils.parseSingleStatement("SELECT 1 FROM t GROUP BY ROLLUP(a), b", DbType.mysql));
    }
}
