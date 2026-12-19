package com.alibaba.druid.bvt.sql.odps.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.expr.SQLGroupingSetExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectGroupByClause;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class Issue6662 {
    @Test
    public void groupingSetsWithoutCommaAfterColumn() {
        String sql = "SELECT count(*) FROM t GROUP BY ROLLUP(a), b GROUPING SETS ((a, b), ())";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(sql, DbType.odps);
        SQLSelectGroupByClause groupBy = stmt.getSelect().getQueryBlock().getGroupBy();
        SQLGroupingSetExpr sets = assertInstanceOf(SQLGroupingSetExpr.class, groupBy.getItems().get(2));
        assertFalse(sets.isHasPrefixComma());
        assertEquals("SELECT count(*)\nFROM t\nGROUP BY ROLLUP(a),\n\tb\n\tGROUPING SETS ((a, b), ())", stmt.toString());
    }

    @Test
    public void allAsIdentifierAfterCube() {
        String sql = "SELECT count(*) FROM t GROUP BY CUBE(a), all + 1, all.b";
        assertEquals("SELECT count(*)\nFROM t\nGROUP BY CUBE(a),\n\tall + 1,\n\tall.b",
                SQLUtils.parseSingleStatement(sql, DbType.odps).toString());
    }

    @Test
    public void rollupExpressionsAfterCube() {
        String sql = "SELECT count(*) FROM t GROUP BY CUBE(a), rollup + 1, ROLLUP((b + c) * d)";
        assertEquals("SELECT count(*)\nFROM t\nGROUP BY CUBE(a),\n\trollup + 1,\n\tROLLUP((b + c) * d)",
                SQLUtils.parseSingleStatement(sql, DbType.odps).toString());
    }
}
