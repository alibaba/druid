package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4490 {
    @Test
    public void testUpdate() {
        String sql = "UPDATE t\nSET doc = doc #- '{0}'\nWHERE id = 1";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
    }

    @Test
    public void testCompact() {
        String sql = "select t.doc#-'{a,b}' from t";
        String expected = "SELECT t.doc #- '{a,b}'\nFROM t";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.postgresql).toString());
    }

    @Test
    public void testOtherOperators() {
        String sql = "SELECT doc #> '{a}', doc #>> '{b}'\n\t, a - b\nFROM t";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
    }
}
