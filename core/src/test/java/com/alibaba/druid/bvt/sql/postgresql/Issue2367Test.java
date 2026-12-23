package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue2367Test {
    @Test
    public void dropNotNull() {
        String formatted = SQLUtils.parseSingleStatement("alter table t alter c drop not null", DbType.postgresql).toString();
        assertTrue(formatted.contains("ALTER COLUMN c DROP NOT NULL"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void setNotNull() {
        String formatted = SQLUtils.parseSingleStatement("alter table t alter c set not null", DbType.postgresql).toString();
        assertTrue(formatted.contains("ALTER COLUMN c SET NOT NULL"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void explicitColumn() {
        String formatted = SQLUtils.parseSingleStatement("alter table t alter column c drop not null", DbType.postgresql).toString();
        assertTrue(formatted.contains("ALTER COLUMN c DROP NOT NULL"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }
}
