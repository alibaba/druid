package com.alibaba.druid.bvt.sql.hive;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue6054Test {
    @Test
    public void setRole() {
        String formatted = SQLUtils.parseSingleStatement("set role admin", DbType.hive).toString();
        assertEquals("SET ROLE admin", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.hive).toString());
    }

    @Test
    public void setProperty() {
        String formatted = SQLUtils.parseSingleStatement("set role = 1", DbType.hive).toString();
        assertEquals("SET role = 1", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.hive).toString());
    }
}
