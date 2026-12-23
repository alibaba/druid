package com.alibaba.druid.bvt.sql.oracle;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue3790Test {
    @Test
    public void session() {
        String formatted = SQLUtils.parseSingleStatement("alter system kill session '2281,27935'", DbType.oracle).toString();
        assertEquals("ALTER SYSTEM KILL SESSION '2281,27935'", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.oracle).toString());
    }

    @Test
    public void immediate() {
        String formatted = SQLUtils.parseSingleStatement("alter system kill session '12,32,@3' immediate", DbType.oracle).toString();
        assertEquals("ALTER SYSTEM KILL SESSION '12,32,@3' IMMEDIATE", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.oracle).toString());
    }

    @Test
    public void missingSession() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("alter system kill session", DbType.oracle));
    }
}
