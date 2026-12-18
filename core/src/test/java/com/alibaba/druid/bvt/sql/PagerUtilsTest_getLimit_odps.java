package com.alibaba.druid.bvt.sql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.PagerUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PagerUtilsTest_getLimit_odps {
    @Test
    public void test_getLimit_odps_without_limit() {
        assertEquals(-1, PagerUtils.getLimit("select * from t", DbType.odps));
    }

    @Test
    public void test_getLimit_odps_with_limit() {
        assertEquals(10, PagerUtils.getLimit("select * from t limit 10", DbType.odps));
    }

    @Test
    public void test_getLimit_mysql_without_limit() {
        assertEquals(-1, PagerUtils.getLimit("select * from t", DbType.mysql));
    }
}
