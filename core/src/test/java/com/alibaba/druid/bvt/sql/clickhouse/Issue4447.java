package com.alibaba.druid.bvt.sql.clickhouse;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4447 {
    @Test
    public void testCompact() {
        String sql = "select 1=1?1:0 as col1";
        String expected = "SELECT if(1 = 1, 1, 0) AS col1";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.clickhouse).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.clickhouse).toString());
    }

    @Test
    public void testNested() {
        String sql = "select a ? b : c ? d : e from t";
        String expected = "SELECT if(a, b, if(c, d, e))\nFROM t";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.clickhouse).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.clickhouse).toString());
    }

    @Test
    public void testNamedParameter() {
        assertEquals("SELECT :param", SQLUtils.parseSingleStatement("select :param", DbType.clickhouse).toString());
    }
}
