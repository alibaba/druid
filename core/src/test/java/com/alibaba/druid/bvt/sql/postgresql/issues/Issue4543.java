package com.alibaba.druid.bvt.sql.postgresql.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.visitor.ParameterizedOutputVisitorUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class Issue4543 {
    @Test
    public void testUpdate() {
        String sql = "update tableA set fieldA=overlay(fieldA placing '/C98E6480868000014035DE57A560D450' from 1 for 33)";
        assertEquals("UPDATE tableA\nSET fieldA = overlay(fieldA PLACING '/C98E6480868000014035DE57A560D450' FROM 1 FOR 33)",
                SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
        assertEquals("UPDATE tableA\nSET fieldA = overlay(fieldA PLACING ? FROM ? FOR ?)",
                ParameterizedOutputVisitorUtils.parameterize(sql, DbType.postgresql));
    }

    @Test
    public void testExpressionsAndOptionalLength() {
        String sql = "overlay(lower(s) PLACING upper(r) FROM pos + 1)";
        SQLMethodInvokeExpr expr = (SQLMethodInvokeExpr) SQLUtils.toSQLExpr(sql, DbType.postgresql);
        assertEquals(sql, SQLUtils.toSQLString(expr, DbType.postgresql));
        assertEquals("overlay(lower(s) placing upper(r) from pos + 1)",
                SQLUtils.toSQLString(expr, DbType.postgresql, SQLUtils.DEFAULT_LCASE_FORMAT_OPTION));
        assertEquals("overlay(s PLACING r FROM pos FOR n)",
                SQLUtils.toSQLString(SQLUtils.toSQLExpr("overlay(s placing r from pos for n)", DbType.postgresql).clone(),
                        DbType.postgresql));
    }

    @Test
    public void testOrdinaryArgumentsAndMissingFrom() {
        String sql = "SELECT overlay(s, r, pos, n)";
        assertEquals(sql, SQLUtils.parseSingleStatement(sql, DbType.postgresql).toString());
        assertEquals("SELECT substring(s FROM pos FOR n)",
                SQLUtils.parseSingleStatement("select substring(s from pos for n)", DbType.postgresql).toString());
        assertThrows(ParserException.class,
                () -> SQLUtils.parseSingleStatement("SELECT overlay(s PLACING r)", DbType.postgresql));
        assertThrows(ParserException.class,
                () -> SQLUtils.parseSingleStatement("SELECT f(s PLACING r FROM pos)", DbType.postgresql));
    }
}
