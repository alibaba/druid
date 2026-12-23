package com.alibaba.druid.bvt.sql.clickhouse;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5047Test {
    @Test
    public void prefix() {
        String formatted = SQLUtils.parseSingleStatement("select * from t1 ANY LEFT JOIN t2 on t1.id=t2.id", DbType.clickhouse).toString();
        assertTrue(formatted.contains("\n\tANY LEFT JOIN"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.clickhouse).toString());
    }

    @Test
    public void suffix() {
        String formatted = SQLUtils.parseSingleStatement("select * from t1 left any join t2 on t1.id=t2.id", DbType.clickhouse).toString();
        assertTrue(formatted.contains("\n\tANY LEFT JOIN"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.clickhouse).toString());
    }

    @Test
    public void alias() {
        String formatted = SQLUtils.parseSingleStatement("select * from t1 as a any left join t2 b on a.id=b.id", DbType.clickhouse).toString();
        assertTrue(formatted.contains("a\n\tANY LEFT JOIN"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.clickhouse).toString());
    }

    @Test
    public void plain() {
        String formatted = SQLUtils.parseSingleStatement("select * from t1 left join t2 on t1.id=t2.id", DbType.clickhouse).toString();
        assertTrue(formatted.contains("\n\tLEFT JOIN"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.clickhouse).toString());
    }
}
