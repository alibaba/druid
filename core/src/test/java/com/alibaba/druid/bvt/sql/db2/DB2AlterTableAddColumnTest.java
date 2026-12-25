/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.bvt.sql.db2;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DB2AlterTableAddColumnTest {
    @Test
    public void testAddColumn() {
        assertRoundTrip(
                "ALTER TABLE DB21.students1 ADD COLUMN \"status\" INT NOT NULL DEFAULT 0",
                "ALTER TABLE DB21.students1\n\tADD COLUMN \"status\" INT DEFAULT 0 NOT NULL",
                DbType.db2, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    @Test
    public void testAddColumnLowerCase() {
        assertRoundTrip(
                "ALTER TABLE DB21.students1 ADD COLUMN \"status\" INT NOT NULL DEFAULT 0",
                "alter table DB21.students1\n\tadd column \"status\" INT default 0 not null",
                DbType.db2, SQLUtils.DEFAULT_LCASE_FORMAT_OPTION);
    }

    @Test
    public void testAddWithoutColumnKeyword() {
        assertRoundTrip(
                "ALTER TABLE students ADD status INT",
                "ALTER TABLE students\n\tADD COLUMN status INT",
                DbType.db2, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    @Test
    public void testMultipleDefinitions() {
        assertRoundTrip(
                "ALTER TABLE students ADD COLUMN status INT, note VARCHAR(20)",
                "ALTER TABLE students\n\tADD COLUMN status INT\n\tADD COLUMN note VARCHAR(20)",
                DbType.db2, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    @Test
    public void testRepeatedAddClauses() {
        assertRoundTrip(
                "ALTER TABLE students ADD COLUMN status INT ADD COLUMN note VARCHAR(20)",
                "ALTER TABLE students\n\tADD COLUMN status INT\n\tADD COLUMN note VARCHAR(20)",
                DbType.db2, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    @Test
    public void testRepeatedAddCompact() {
        assertRoundTrip(
                "ALTER TABLE students ADD COLUMN status INT, note VARCHAR(20)",
                "alter table students add column status INT add column note VARCHAR(20)",
                DbType.db2, new SQLUtils.FormatOption(false, false));
    }

    @Test
    public void testAddColumnAndConstraint() {
        assertRoundTrip(
                "ALTER TABLE students ADD COLUMN id INT NOT NULL ADD PRIMARY KEY (id)",
                "ALTER TABLE students\n\tADD COLUMN id INT NOT NULL\n\tADD PRIMARY KEY (id)",
                DbType.db2, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    @Test
    public void testPostgresqlRetainsComma() {
        assertRoundTrip(
                "ALTER TABLE students ADD COLUMN status INT, ADD COLUMN note VARCHAR(20)",
                "ALTER TABLE students\n\tADD COLUMN status INT,\n\tADD COLUMN note VARCHAR(20)",
                DbType.postgresql, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    @Test
    public void testMysqlRetainsGroupedColumns() {
        assertRoundTrip(
                "ALTER TABLE students ADD (status INT, note VARCHAR(20))",
                "ALTER TABLE students\n\tADD COLUMN (status INT, note VARCHAR(20))",
                DbType.mysql, SQLUtils.DEFAULT_FORMAT_OPTION);
    }

    private static void assertRoundTrip(String sql, String expected, DbType dbType, SQLUtils.FormatOption option) {
        SQLStatement statement = SQLUtils.parseSingleStatement(sql, dbType);
        String formatted = SQLUtils.toSQLString(statement, dbType, option);
        assertEquals(expected, formatted);
        SQLStatement reparsed = SQLUtils.parseSingleStatement(formatted, dbType);
        assertEquals(formatted, SQLUtils.toSQLString(reparsed, dbType, option));
    }
}
