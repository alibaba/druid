package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLArrayExpr;
import com.alibaba.druid.sql.dialect.postgresql.ast.expr.PGArraySliceExpr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

public class PGArraySliceTest {
    @Test
    public void multidimensionalSlice() {
        String sql = "SELECT unnest(rate_tags[1:][1:1])";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
    }

    @Test
    public void spacesAroundColon() {
        SQLExpr expr = SQLUtils.toSQLExpr("a[1 : 2]", DbType.postgresql);
        assertEquals("a[1:2]", SQLUtils.toPGString(expr));
    }

    @Test
    public void boundsBelongToClonedSlice() {
        SQLArrayExpr array = (SQLArrayExpr) SQLUtils.toSQLExpr("a[lo:hi]", DbType.postgresql);
        PGArraySliceExpr slice = (PGArraySliceExpr) array.getValues().get(0);
        PGArraySliceExpr copy = slice.clone();
        assertEquals(slice, copy);
        assertNotSame(slice.getLower(), copy.getLower());
        assertNotSame(slice.getUpper(), copy.getUpper());
        assertSame(copy, copy.getLower().getParent());
        assertSame(copy, copy.getUpper().getParent());
    }

    @Test
    public void namedParameterOutsideSlice() {
        String sql = "SELECT a[1:2], :name";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
    }

    @Test
    public void sliceBounds() {
        for (String s : new String[] {"a[:]", "a[:3]", "a[2:]", "a[1:4][2]",
                "a[lo + 1:hi - 1]", "a[1]", "a[1][2]", "a[?]", "a[1::int]", "a[:3][1:]"}) {
            SQLExpr expr = SQLUtils.toSQLExpr(s, DbType.postgresql);
            assertEquals(s, SQLUtils.toPGString(expr));
            assertEquals(s, SQLUtils.toPGString(expr.clone()));
        }
    }
}
