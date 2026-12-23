package com.alibaba.druid.bvt.sql.mariadb;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5073Test {
    @Test
    public void waitClause() {
        String formatted = SQLUtils.parseSingleStatement("alter table t wait 10 add column a int", DbType.mariadb).toString();
        assertTrue(formatted.contains("TABLE t WAIT 10"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.mariadb).toString());
    }

    @Test
    public void noWait() {
        String formatted = SQLUtils.parseSingleStatement("alter table t nowait add id int", DbType.mariadb).toString();
        assertTrue(formatted.contains("TABLE t NOWAIT"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.mariadb).toString());
    }

    @Test
    public void withoutTimeout() {
        String formatted = SQLUtils.parseSingleStatement("alter table t add id int", DbType.mariadb).toString();
        assertTrue(formatted.contains("ADD COLUMN id int"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.mariadb).toString());
    }

    @Test
    public void missingTimeout() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("alter table t wait add id int", DbType.mariadb));
    }
}
