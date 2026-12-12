package com.alibaba.druid.bvt.sql.oracle.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleCreateTableStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleCreateTableStatement.DeferredSegmentCreation;
import com.alibaba.druid.sql.parser.ParserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class Issue6324 {

    @ParameterizedTest
    @EnumSource(value = DbType.class, names = { "oracle", "oceanbase_oracle", "polardb2" })
    public void segmentAsColumnAlias(DbType dbType) {
        String sql = "select bill_segment segment from t_billsas";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(sql, dbType);
        assertEquals("segment", stmt.getSelect().getQueryBlock().getSelectItem(0).getAlias());

        String formatted = SQLUtils.toSQLString(stmt, dbType);
        assertEquals("SELECT bill_segment AS segment\nFROM t_billsas", formatted);
        SQLSelectStatement reparsed = (SQLSelectStatement) SQLUtils.parseSingleStatement(formatted, dbType);
        assertEquals("segment", reparsed.getSelect().getQueryBlock().getSelectItem(0).getAlias());
    }

    @Test
    public void segmentBeforeComma() {
        String sql = "select b.bill_segment Segment, b.id from t_billsas b";
        SQLSelectStatement stmt = (SQLSelectStatement) SQLUtils.parseSingleStatement(sql, DbType.oracle);
        assertEquals("Segment", stmt.getSelect().getQueryBlock().getSelectItem(0).getAlias());
        assertEquals("SELECT b.bill_segment AS Segment, b.id\nFROM t_billsas b", stmt.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = { "KEY", "INTERVAL", "CONSTRAINT" })
    public void rejectSecondAlias(String keyword) {
        String sql = "select bill_segment segment " + keyword + " from t_billsas";
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement(sql, DbType.oracle));
    }

    @ParameterizedTest
    @EnumSource(DeferredSegmentCreation.class)
    public void segmentCreationClause(DeferredSegmentCreation mode) {
        String sql = "CREATE TABLE t_billsas (id NUMBER) SEGMENT CREATION " + mode;
        OracleCreateTableStatement ddl = (OracleCreateTableStatement) SQLUtils.parseSingleStatement(sql, DbType.oracle);
        assertEquals(mode, ddl.getDeferredSegmentCreation());
    }
}
