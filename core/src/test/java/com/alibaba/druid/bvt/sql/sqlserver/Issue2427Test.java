package com.alibaba.druid.bvt.sql.sqlserver;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue2427Test {
    @Test
    public void user() {
        String formatted = SQLUtils.parseSingleStatement("execute as user = 'dbo'", DbType.sqlserver).toString();
        assertEquals("EXECUTE AS USER = 'dbo'", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void login() {
        String formatted = SQLUtils.parseSingleStatement("exec as login = 'admin'", DbType.sqlserver).toString();
        assertEquals("EXECUTE AS LOGIN = 'admin'", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void procedure() {
        String formatted = SQLUtils.parseSingleStatement("exec dbo.p 42", DbType.sqlserver).toString();
        assertEquals("EXEC dbo.p 42", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void missingPrincipal() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("execute as user =", DbType.sqlserver));
    }
}
