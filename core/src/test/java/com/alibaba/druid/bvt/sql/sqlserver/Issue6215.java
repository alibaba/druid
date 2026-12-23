package com.alibaba.druid.bvt.sql.sqlserver;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue6215 {
    @Test
    public void testHashJoin() {
        String sql = "select * from [order] o left join order_product op on o.id = op.order_id option(HASH JOIN)";
        String formatted = SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString();
        assertEquals("OPTION(HASH JOIN)", formatted.substring(formatted.indexOf("OPTION(")));
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void testMixedHints() {
        String sql = "SELECT *\nFROM t\nOPTION(LOOP JOIN, MERGE JOIN)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.sqlserver).toString());
    }
}
