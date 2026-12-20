package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.statement.SQLCreateSequenceStatement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PGCreateSequenceTest {
    @Test
    public void testSequenceType() {
        String sql = "CREATE SEQUENCE table_name_id_seq AS integer";
        SQLCreateSequenceStatement stmt = (SQLCreateSequenceStatement)
                SQLUtils.parseSingleStatement(sql, DbType.postgresql);

        assertFalse(stmt.isIfNotExists());
        assertEquals("integer", stmt.getDataType().getName());
        assertSame(stmt, stmt.getDataType().getParent());
        assertSame(stmt.getDataType(), stmt.getChildren().get(1));
        assertEquals(sql, stmt.toString());
    }

    @Test
    public void testIfNotExistsWithoutType() {
        String sql = "CREATE SEQUENCE IF NOT EXISTS seq START WITH 1 INCREMENT BY 1 CACHE 20";
        SQLCreateSequenceStatement stmt = (SQLCreateSequenceStatement)
                SQLUtils.parseSingleStatement(sql, DbType.postgresql);

        assertTrue(stmt.isIfNotExists());
        assertNull(stmt.getDataType());
        assertEquals(sql, stmt.toString());
    }

    @Test
    public void testSequenceOptions() {
        String sql = "CREATE SEQUENCE IF NOT EXISTS public.seq AS bigint START WITH 1 INCREMENT BY 2 CACHE 20";
        SQLCreateSequenceStatement stmt = (SQLCreateSequenceStatement)
                SQLUtils.parseSingleStatement(sql, DbType.postgresql);

        assertTrue(stmt.isIfNotExists());
        assertEquals(sql, stmt.toString());
        assertEquals("create sequence if not exists public.seq as bigint start with 1 increment by 2 cache 20",
                stmt.toLowerCaseString());
    }
}
