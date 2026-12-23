package com.alibaba.druid.bvt.sql.oracle;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue3231 {
    @Test
    public void testOff() {
        String sql = "set define off";
        String expected = "SET DEFINE OFF";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.oracle).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.oracle).toString());
    }

    @Test
    public void testOn() {
        String sql = "SET DEFINE ON";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.oracle).toString());
    }

    @Test
    public void testOrdinaryAssignment() {
        String sql = "SET x := 1";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.oracle).toString());
    }
}
