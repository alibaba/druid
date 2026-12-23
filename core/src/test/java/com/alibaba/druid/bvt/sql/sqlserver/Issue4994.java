package com.alibaba.druid.bvt.sql.sqlserver;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4994 {
    @Test
    public void testClustered() {
        String sql = "create clustered index IDX_T_ID on T_TABLE (ID)";
        String expected = "CREATE CLUSTERED INDEX IDX_T_ID ON T_TABLE (ID)";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.sqlserver).toString());
    }

    @Test
    public void testNonClustered() {
        String sql = "CREATE NONCLUSTERED INDEX idx ON t (id DESC)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString());
    }

    @Test
    public void testUnique() {
        String sql = "CREATE UNIQUE CLUSTERED INDEX idx ON t (id)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString());
    }
}
