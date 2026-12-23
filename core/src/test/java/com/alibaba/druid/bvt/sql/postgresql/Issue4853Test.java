package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue4853Test {
    @Test
    public void noCycle() {
        String formatted = SQLUtils.parseSingleStatement("create sequence seq_sys_user_id increment by 1 minvalue 1 maxvalue 9223372036854775807 start with 1 cache 1 no cycle", DbType.postgresql).toString();
        assertTrue(formatted.contains(" NO CYCLE"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void cycle() {
        String formatted = SQLUtils.parseSingleStatement("create sequence s cycle", DbType.postgresql).toString();
        assertEquals("CREATE SEQUENCE s CYCLE", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }

    @Test
    public void compact() {
        String formatted = SQLUtils.parseSingleStatement("create sequence s nocycle", DbType.postgresql).toString();
        assertEquals("CREATE SEQUENCE s NO CYCLE", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.postgresql).toString());
    }
}
