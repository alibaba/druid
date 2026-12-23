package com.alibaba.druid.bvt.sql.h2;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue4721Test {
    @Test
    public void identityWithKey() {
        String formatted = SQLUtils.parseSingleStatement("create table t(id bigint identity(1,1) primary key)", DbType.h2).toString();
        assertTrue(formatted.contains("bigint IDENTITY (1, 1) PRIMARY KEY"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void nonDefaultStep() {
        String formatted = SQLUtils.parseSingleStatement("create table t(id int identity(2,3))", DbType.h2).toString();
        assertTrue(formatted.contains("int IDENTITY (2, 3)"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void plain() {
        String formatted = SQLUtils.parseSingleStatement("create table t(id int primary key)", DbType.h2).toString();
        assertTrue(formatted.contains("int PRIMARY KEY"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.h2).toString());
    }

    @Test
    public void existingAutoIncrementFormat() {
        String sql = "create table t(id int not null auto_increment (1,1))";
        String formatted = SQLUtils.parseSingleStatement(sql, DbType.h2).toString();
        assertTrue(formatted.contains("AUTO_INCREMENT NOT NULL AS IDENTITY (1, 1)"), formatted);
    }
}
