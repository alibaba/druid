package com.alibaba.druid.bvt.sql.sqlite;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5157Test {
    @Test
    public void values() {
        String formatted = SQLUtils.parseSingleStatement("replace into sys_user_online(id, name) values (?, ?), (?, ?)", DbType.sqlite).toString();
        assertEquals("REPLACE INTO sys_user_online (id, name)\nVALUES (?, ?), (?, ?)", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlite).toString());
    }

    @Test
    public void select() {
        String formatted = SQLUtils.parseSingleStatement("replace into t select id from src", DbType.sqlite).toString();
        assertTrue(formatted.contains("REPLACE INTO t\nSELECT id"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlite).toString());
    }

    @Test
    public void longForm() {
        String formatted = SQLUtils.parseSingleStatement("insert or replace into t(id) values (1)", DbType.sqlite).toString();
        assertTrue(formatted.contains("REPLACE INTO t (id)"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlite).toString());
    }

    @Test
    public void plain() {
        String formatted = SQLUtils.parseSingleStatement("insert into t values (1)", DbType.sqlite).toString();
        assertTrue(formatted.contains("INSERT INTO t"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlite).toString());
    }

    @Test
    public void missingInput() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () ->
                SQLUtils.parseSingleStatement("replace into t(id)", DbType.sqlite));
    }
}
