package com.alibaba.druid.bvt.sql.blink;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLIntervalExpr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BlinkIntervalTest {
    @Test
    public void testHopIntervalPrecision() {
        String sql = "select count(*) from t group by hop(ts, interval '60' seconds(8), interval '600' seconds(8)), ip";
        SQLStatement stmt = SQLUtils.parseSingleStatement(sql, DbType.blink);
        String expected = "SELECT count(*)\nFROM t"
                + "\nGROUP BY hop(ts, INTERVAL '60' SECOND(8), INTERVAL '600' SECOND(8)), ip";
        assertEquals(expected, SQLUtils.toSQLString(stmt, DbType.blink));
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.blink).toString());
    }

    @Test
    public void testPrecisionInIntervalExpression() {
        SQLIntervalExpr interval = (SQLIntervalExpr) SQLUtils.toSQLExpr("interval '60' second(8)", DbType.blink);
        SQLExpr copy = interval.clone();
        assertEquals(interval, copy);
        assertEquals("INTERVAL '60' SECOND(8)", copy.toString());
        StringBuilder buf = new StringBuilder();
        interval.output(buf);
        assertEquals("INTERVAL '60' SECOND(8)", buf.toString());
        assertNotEquals(interval, SQLUtils.toSQLExpr("interval '60' second(3)", DbType.blink));
        assertEquals("INTERVAL '60' SECOND", SQLUtils.toSQLExpr("interval '60' second", DbType.blink).toString());
    }
}
