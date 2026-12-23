package com.alibaba.druid.bvt.sql.clickhouse;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4602 {
    @Test
    public void testDatabases() {
        String sql = "show databases";
        String expected = "SHOW DATABASES";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.clickhouse).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.clickhouse).toString());
    }

    @Test
    public void testLike() {
        String sql = "SHOW DATABASES LIKE 'logs%'";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.clickhouse).toString());
    }
}
