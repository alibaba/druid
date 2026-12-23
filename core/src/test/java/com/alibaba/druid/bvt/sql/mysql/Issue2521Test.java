package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue2521Test {
    @Test
    public void notLess() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("select * from t where age !< 21", DbType.mysql));
    }

    @Test
    public void notGreater() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("select * from t where age !> 21", DbType.mysql));
    }

    @Test
    public void supported() {
        String formatted = SQLUtils.parseSingleStatement("select a >= b from t", DbType.mysql).toString();
        assertEquals("SELECT a >= b\nFROM t", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.mysql).toString());
    }

    @Test
    public void sqlServer() {
        assertEquals("SELECT a !< b", SQLUtils.parseSingleStatement("select a !< b", DbType.sqlserver).toString());
    }
}
