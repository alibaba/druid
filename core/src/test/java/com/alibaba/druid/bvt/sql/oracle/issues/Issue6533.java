package com.alibaba.druid.bvt.sql.oracle.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue6533 {
    @Test
    public void atLocal() {
        assertRoundTrip("AT LOCAL", "at local");
    }

    @Test
    public void atTimeZoneRegion() {
        assertRoundTrip("AT TIME ZONE 'Asia/Shanghai'", "at time zone 'Asia/Shanghai'");
    }

    @Test
    public void atTimeZoneSession() {
        assertRoundTrip("AT TIME ZONE SESSIONTIMEZONE", "at time zone SESSIONTIMEZONE");
    }

    private static void assertRoundTrip(String upperClause, String lowerClause) {
        String sql = "SELECT CURRENT_TIMESTAMP(6) " + upperClause + "\nFROM DUAL";
        SQLStatement stmt = SQLUtils.parseSingleStatement(sql, DbType.oracle);
        String lower = stmt.toLowerCaseString();

        assertEquals("select CURRENT_TIMESTAMP(6) " + lowerClause + "\nfrom DUAL", lower);
        assertEquals(sql, SQLUtils.parseSingleStatement(lower, DbType.oracle).toString());
    }
}
