package com.alibaba.druid.bvt.sql.postgresql.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4365 {
    @Test
    public void testCaseCondition() {
        assertEquals(format("SELECT CASE WHEN online = '' OR online IS NULL THEN '0' ELSE online END FROM t"),
                format("SELECT CASE WHEN online = '' OR online ISNULL THEN '0' ELSE online END FROM t"));
    }

    @Test
    public void testNullPredicates() {
        assertEquals(format("SELECT a IS NULL FROM t WHERE b IS NOT NULL AND c IS NULL"),
                format("SELECT a isnull FROM t WHERE b NotNull AND c IsNull"));
    }

    @Test
    public void testQualifiedColumnAndAlias() {
        assertEquals(format("SELECT t.a IS NOT NULL OR b IS NULL AS flag FROM t"),
                format("SELECT t.a NOTNULL OR b ISNULL AS flag FROM t"));
    }

    @Test
    public void testQuotedAlias() {
        assertEquals("SELECT a AS \"isnull\"", format("SELECT a AS \"isnull\""));
    }

    private static String format(String sql) {
        return SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString();
    }
}
