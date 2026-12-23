package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4633 {
    @Test
    public void testOnly() {
        String sql = "select id, name from only student";
        String expected = "SELECT id, name\nFROM ONLY student";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.postgresql).toString());
    }

    @Test
    public void testAlias() {
        String sql = "SELECT s.id FROM ONLY (app.student) s WHERE s.id = 1";
        String expected = "SELECT s.id\nFROM ONLY app.student s\nWHERE s.id = 1";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.postgresql).toString());
    }

    @Test
    public void testPlain() {
        String sql = "SELECT id\nFROM student";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
    }
}
