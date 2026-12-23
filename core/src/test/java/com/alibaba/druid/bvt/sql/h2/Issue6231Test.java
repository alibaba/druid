package com.alibaba.druid.bvt.sql.h2;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.visitor.ParameterizedOutputVisitorUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue6231Test {
    @Test
    public void modify() {
        String formatted = SQLUtils.parseSingleStatement("ALTER TABLE IF EXISTS INSTANCE_INFO MODIFY IP CHARACTER VARYING(100)", DbType.h2).toString();
        assertTrue(formatted.contains("ALTER COLUMN IP"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void explicitColumn() {
        String formatted = SQLUtils.parseSingleStatement("alter table t modify column addr varchar(45)", DbType.h2).toString();
        assertTrue(formatted.contains("ALTER COLUMN addr"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void parameterized() {
        String sql = "ALTER TABLE IF EXISTS INSTANCE_INFO MODIFY IP CHARACTER VARYING(100)";
        String result = ParameterizedOutputVisitorUtils.parameterize(sql, DbType.h2);
        assertTrue(result.contains("IP"), result);
    }
}
