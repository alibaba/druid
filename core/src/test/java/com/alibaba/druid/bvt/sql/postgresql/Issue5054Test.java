package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5054Test {
    @Test
    public void wildcard() {
        String formatted = SQLUtils.parseSingleStatement("select distinct on(device_id) * from vehicle", DbType.postgresql).toString();
        assertEquals("SELECT DISTINCT ON (device_id) *\nFROM vehicle", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void multipleKeys() {
        String formatted = SQLUtils.parseSingleStatement("select distinct on(a,b) a,b from t", DbType.postgresql).toString();
        assertEquals("SELECT DISTINCT ON (a, b) a, b\nFROM t", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void ordinaryDistinct() {
        String formatted = SQLUtils.parseSingleStatement("select distinct a * b from t", DbType.postgresql).toString();
        assertEquals("SELECT DISTINCT a * b\nFROM t", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void emptyKeyList() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () ->
                SQLUtils.parseSingleStatement("select distinct on () * from t", DbType.postgresql));
    }
}
