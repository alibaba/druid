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
package com.alibaba.druid.bvt.sql.oracle.alter;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableDropConstraint;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableStatement;
import com.alibaba.druid.sql.dialect.oracle.parser.OracleStatementParser;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleSchemaStatVisitor;
import com.alibaba.druid.sql.parser.Token;
import com.alibaba.druid.util.JdbcConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OracleAlterTableTest_drop_constraint {
    @Test
    public void test_alter_constraint() throws Exception {
        String sql = "alter table TUSER drop constraint UK_084c17821a8f47e8b31fbb126b6";
        OracleStatementParser parser = new OracleStatementParser(sql);
        SQLStatement stmt = parser.parseStatementList().get(0);
        parser.match(Token.EOF);

        OracleSchemaStatVisitor visitor = new OracleSchemaStatVisitor();
        stmt.accept(visitor);

        System.out.println("Tables : " + visitor.getTables());
        System.out.println("fields : " + visitor.getColumns());
        System.out.println("coditions : " + visitor.getConditions());
        System.out.println("orderBy : " + visitor.getOrderByColumns());

        String output = SQLUtils.toSQLString(stmt, JdbcConstants.ORACLE);
        assertEquals("ALTER TABLE TUSER" +
                "\n\tDROP CONSTRAINT UK_084c17821a8f47e8b31fbb126b6", output);

        assertEquals(1, visitor.getTables().size());
        assertEquals(0, visitor.getColumns().size());
    }

    @Test
    public void test_alter_constraint_drop_index() {
        String sql = "ALTER TABLE supplier DROP CONSTRAINT supplier_uk DROP INDEX;";
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) SQLUtils.parseSingleStatement(sql, DbType.oracle);

        assertEquals(1, stmt.getItems().size());
        SQLAlterTableDropConstraint item = (SQLAlterTableDropConstraint) stmt.getItems().get(0);
        assertEquals(SQLAlterTableDropConstraint.IndexAction.DROP, item.getIndexAction());
        assertEquals("alter table supplier\n\tdrop constraint supplier_uk drop index;",
                SQLUtils.toSQLString(stmt, DbType.oracle, SQLUtils.DEFAULT_LCASE_FORMAT_OPTION));
    }
}
