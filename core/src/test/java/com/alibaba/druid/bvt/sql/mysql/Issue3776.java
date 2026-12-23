package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.parser.ParserException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue3776 {
    @Test
    public void testBareSelect() {
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement("select select 1", DbType.mysql));
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement("select a, select b from t", DbType.mysql));
    }

    @Test
    public void testValidSelectItems() {
        assertNotNull(SQLUtils.parseSingleStatement("select (select 1) as n", DbType.mysql));
        assertNotNull(SQLUtils.parseSingleStatement("select `select` from t", DbType.mysql));
    }
}
