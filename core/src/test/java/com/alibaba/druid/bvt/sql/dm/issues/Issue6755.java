package com.alibaba.druid.bvt.sql.dm.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableAddColumn;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableStatement;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DM (Dameng) ALTER TABLE ... ADD (column ...) parenthesized column definition parsing.
 *
 * @see <a href="https://github.com/alibaba/druid/issues/6755">Issue #6755</a>
 */
public class Issue6755 {
    @Test
    public void test_add_parenthesized_column() {
        String sql = "alter table x add (var3 varchar(4))";
        List<SQLStatement> stmts = SQLUtils.parseStatements(sql, DbType.dm);
        assertEquals(1, stmts.size());
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) stmts.get(0);
        assertEquals(1, stmt.getItems().size());
        SQLAlterTableAddColumn item = (SQLAlterTableAddColumn) stmt.getItems().get(0);
        assertEquals(1, item.getColumns().size());
        assertEquals("var3", item.getColumns().get(0).getColumnName());
        String output = SQLUtils.toSQLString(stmt, DbType.dm);
        assertTrue(output.contains("var3"));
        assertTrue(output.contains("varchar(4)"));
    }

    @Test
    public void test_add_parenthesized_multiple_columns() {
        String sql = "alter table x add (var3 varchar(4), var4 int)";
        List<SQLStatement> stmts = SQLUtils.parseStatements(sql, DbType.dm);
        assertEquals(1, stmts.size());
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) stmts.get(0);
        SQLAlterTableAddColumn item = (SQLAlterTableAddColumn) stmt.getItems().get(0);
        assertEquals(2, item.getColumns().size());
        assertEquals("var3", item.getColumns().get(0).getColumnName());
        assertEquals("var4", item.getColumns().get(1).getColumnName());
    }

    @Test
    public void test_add_parenthesized_column_with_constraint() {
        String sql = "alter table x add (var3 varchar(4) not null)";
        List<SQLStatement> stmts = SQLUtils.parseStatements(sql, DbType.dm);
        assertEquals(1, stmts.size());
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) stmts.get(0);
        SQLAlterTableAddColumn item = (SQLAlterTableAddColumn) stmt.getItems().get(0);
        assertEquals(1, item.getColumns().size());
        assertEquals("var3", item.getColumns().get(0).getColumnName());
        assertTrue(SQLUtils.toSQLString(stmt, DbType.dm).contains("NOT NULL"));
    }

    @Test
    public void test_add_parenthesized_column_oracle() {
        String sql = "ALTER TABLE wl_service_record add ( service_type VARCHAR2(32) )";
        List<SQLStatement> stmts = SQLUtils.parseStatements(sql, DbType.oracle);
        assertEquals(1, stmts.size());
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) stmts.get(0);
        SQLAlterTableAddColumn item = (SQLAlterTableAddColumn) stmt.getItems().get(0);
        assertEquals(1, item.getColumns().size());
        assertEquals("service_type", item.getColumns().get(0).getColumnName());
    }
}
