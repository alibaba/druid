package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue2845 {
    @Test
    public void testVariables() {
        String sql = "select a, b into @x, @y from t";
        String expected = "SELECT a, b\nINTO @x, @y\nFROM t";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.mysql).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.mysql).toString());
    }

    @Test
    public void testSingle() {
        String sql = "SELECT a\nINTO @x\nFROM t";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.mysql).toString());
    }
}
