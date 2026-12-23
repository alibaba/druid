package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4764 {
    @Test
    public void testBinary() {
        String sql = "CREATE TABLE s (\n\ta enum('a', 'b', 'c') CHARACTER SET binary COLLATE binary\n)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.mysql).toString());
    }

    @Test
    public void testNamed() {
        String sql = "CREATE TABLE s (\n\ta varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin\n)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.mysql).toString());
    }
}
