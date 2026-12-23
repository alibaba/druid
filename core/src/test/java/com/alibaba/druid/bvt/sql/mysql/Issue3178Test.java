package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue3178Test {
    @Test
    public void shorthand() {
        String formatted = SQLUtils.parseSingleStatement("ALTER TABLE t CHARSET=utf8mb4", DbType.mysql).toString();
        assertTrue(formatted.contains("CHARACTER SET = utf8mb4"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.mysql).toString());
    }

    @Test
    public void standard() {
        String formatted = SQLUtils.parseSingleStatement("ALTER TABLE t CHARACTER SET utf8", DbType.mysql).toString();
        assertTrue(formatted.contains("CHARACTER SET = utf8"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.mysql).toString());
    }
}
