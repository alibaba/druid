package com.alibaba.druid.bvt.sql.db2;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.statement.SQLCharacterDataType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.parser.ParserException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DB2CharacterLengthTest {
    @Test
    public void testStringUnits() {
        String sql = "CREATE TABLE t (\"name\" VARCHAR(128 OCTETS), code CHAR(8 codeunits32), note VARCHAR(64))";
        SQLCreateTableStatement stmt = (SQLCreateTableStatement) SQLUtils.parseSingleStatement(sql, DbType.db2);
        SQLCharacterDataType type = (SQLCharacterDataType) stmt.getColumnDefinitions().get(0).getDataType();
        assertEquals(128, type.getLength());
        assertEquals("OCTETS", type.getCharType());

        String formatted = "CREATE TABLE t (\n"
                + "\t\"name\" VARCHAR(128 OCTETS),\n"
                + "\tcode CHAR(8 CODEUNITS32),\n"
                + "\tnote VARCHAR(64)\n"
                + ")";
        assertEquals(formatted, stmt.toString());
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.db2).toString());
    }

    @Test
    public void testCast() {
        String sql = "SELECT CAST(name AS VARCHAR(40 OCTETS)) FROM t";
        assertEquals("SELECT CAST(name AS VARCHAR(40 OCTETS))\nFROM t",
                SQLUtils.parseSingleStatement(sql, DbType.db2).toString());
    }

    @Test
    public void testInvalidUnit() {
        assertThrows(ParserException.class, () ->
                SQLUtils.parseSingleStatement("CREATE TABLE t (c VARCHAR(128 UNKNOWN))", DbType.db2));
        assertThrows(ParserException.class, () ->
                SQLUtils.parseSingleStatement("CREATE TABLE t (c VARCHAR(128 OCTETS))", DbType.mysql));
    }
}
