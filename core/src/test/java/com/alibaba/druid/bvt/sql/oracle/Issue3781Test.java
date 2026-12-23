package com.alibaba.druid.bvt.sql.oracle;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue3781Test {
    @Test
    public void lock() {
        String formatted = SQLUtils.parseSingleStatement("alter user test123 account lock", DbType.oracle).toString();
        assertEquals("ALTER USER test123 ACCOUNT LOCK", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.oracle).toString());
    }

    @Test
    public void unlock() {
        String formatted = SQLUtils.parseSingleStatement("alter user \"SomeUser\" account unlock", DbType.oracle).toString();
        assertEquals("ALTER USER \"SomeUser\" ACCOUNT UNLOCK", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.oracle).toString());
    }

    @Test
    public void missingAction() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("alter user test123 account", DbType.oracle));
    }

    @Test
    public void invalidAction() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("alter user test123 account invalid", DbType.oracle));
    }
}
