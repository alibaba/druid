package com.alibaba.druid.bvt.sql.h2;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue3863Test {
    @Test
    public void marker() {
        String formatted = SQLUtils.parseSingleStatement("insert into tb (c1) values (? format json)", DbType.h2).toString();
        assertTrue(formatted.contains("? FORMAT JSON"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void literal() {
        String formatted = SQLUtils.parseSingleStatement("select '{}' format json", DbType.h2).toString();
        assertEquals("SELECT '{}' FORMAT JSON", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void alias() {
        String formatted = SQLUtils.parseSingleStatement("select c1 format from tb", DbType.h2).toString();
        assertTrue(formatted.contains("format"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void ordinary() {
        String formatted = SQLUtils.parseSingleStatement("select -1", DbType.h2).toString();
        assertEquals("SELECT -1", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }
}
