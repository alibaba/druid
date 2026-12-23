package com.alibaba.druid.bvt.sql.sqlserver;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4742 {
    @Test
    public void testNotNull() {
        String sql = "create table t (id int identity(2,3) not null)";
        String expected = "CREATE TABLE t (\n\tid int IDENTITY (2, 3) NOT NULL\n)";
        assertEquals(expected, SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString());
        assertEquals(expected, SQLUtils.parseSingleStatement(expected, DbType.sqlserver).toString());
    }

    @Test
    public void testWithoutConstraint() {
        String sql = "CREATE TABLE t (\n\tid int IDENTITY (1, 1)\n)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString());
    }
}
