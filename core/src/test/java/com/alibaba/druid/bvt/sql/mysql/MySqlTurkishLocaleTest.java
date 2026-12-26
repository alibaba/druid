package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MySqlTurkishLocaleTest {
    @Test
    public void testLowerCaseKeywordsWithTurkishLocale() {
        Locale locale = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));

            String[] sqls = {
                    "select d + interval 1 minute from t",
                    "select date_add(d, interval 1 microsecond) from t",
                    "select extract(minute from d) from t",
                    "create event e on schedule every 1 minute do select 1",
                    "xa begin 'a'",
                    "xa commit 'a'"
            };
            for (String sql : sqls) {
                assertEquals(1, SQLUtils.parseStatements(sql, DbType.mysql).size(), sql);
            }
        } finally {
            Locale.setDefault(locale);
        }
    }
}
