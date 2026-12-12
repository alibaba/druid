package com.alibaba.druid.bvt.sql.postgresql.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.redshift.parser.RedshiftStatementParser;
import com.alibaba.druid.sql.parser.ParserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Issue6669 {
    @ParameterizedTest
    @CsvSource({
            "TEMPORARY, TEMPORARY",
            "temp, TEMPORARY",
            "local temporary, LOCAL TEMPORARY",
            "LOCAL TEMP, LOCAL TEMPORARY",
            "GLOBAL TEMPORARY, GLOBAL TEMPORARY",
            "GLOBAL TEMP, GLOBAL TEMPORARY"
    })
    public void temporaryTable(String modifier, String expected) {
        String sql = "CREATE " + modifier + " TABLE t (id INT)";
        SQLCreateTableStatement stmt = (SQLCreateTableStatement) SQLUtils.parseSingleStatement(sql, DbType.postgresql);
        assertTrue(stmt.isTemporary());
        assertEquals("CREATE " + expected + " TABLE t (\n\tid INT\n)", SQLUtils.toPGString(stmt));
    }

    @ParameterizedTest
    @ValueSource(strings = {"DIMENSION TEMP", "TEMP DIMENSION", "LOCAL", "LOCAL TEMP DIMENSION", "`TEMPORARY`"})
    public void invalidModifiers(String modifiers) {
        String sql = "CREATE " + modifiers + " TABLE t (id INT)";
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement(sql, DbType.postgresql));
    }

    @ParameterizedTest
    @ValueSource(strings = {"TEMP", "TEMPORARY"})
    public void bareTempRejectedByOracle(String modifier) {
        String sql = "CREATE " + modifier + " TABLE t (id NUMBER)";
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement(sql, DbType.oracle));
    }

    @Test
    public void redshiftRejectsRepeatedTemp() {
        RedshiftStatementParser parser = new RedshiftStatementParser("CREATE TEMP TEMP TABLE t (id INT)");
        assertThrows(ParserException.class, parser::parseCreateTable);
    }
}
