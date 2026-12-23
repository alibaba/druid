package com.alibaba.druid.bvt.sql.sqlserver;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue4772Test {
    @Test
    public void block() {
        String formatted = SQLUtils.parseSingleStatement("while @i < 10 begin set @i = @i + 1 end", DbType.sqlserver).toString();
        assertTrue(formatted.contains("BEGIN\n\tSET @i = @i + 1\nEND"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void single() {
        String formatted = SQLUtils.parseSingleStatement("while @i < 10 set @i = @i + 1", DbType.sqlserver).toString();
        assertTrue(formatted.contains("BEGIN\n\tSET @i = @i + 1\nEND"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void missingBody() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("while @i < 10", DbType.sqlserver));
    }

    @Test
    public void followingStatement() {
        assertEquals(2, SQLUtils.parseStatements("while @i < 10 set @i = @i + 1; select 1", DbType.sqlserver).size());
    }
}
