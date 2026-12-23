package com.alibaba.druid.bvt.sql.hive;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.dialect.hive.ast.HiveInsertStatement;
import com.alibaba.druid.sql.visitor.ParameterizedOutputVisitorUtils;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5384 {
    @Test
    public void testDirectoryWithRowFormat() {
        HiveInsertStatement stmt = parse("insert overwrite directory '/tmp/out' row format delimited "
                + "fields terminated by ','SELECT * FROM tmp.src");
        String sql = "INSERT OVERWRITE DIRECTORY '/tmp/out'\nROW FORMAT DELIMITED\n\tFIELDS TERMINATED BY ','\nSELECT *\nFROM tmp.src";
        assertEquals(sql, stmt.toString());
        assertEquals(sql, parse(sql).toString());
        assertEquals(sql, stmt.clone().toString());
        assertNull(stmt.getTableName());
        assertSame(stmt, stmt.getDirectory().getParent());
        assertSame(stmt, stmt.getRowFormat().getParent());
        String parameterized = ParameterizedOutputVisitorUtils.parameterize(sql, DbType.hive);
        assertEquals(sql.replace("'/tmp/out'", "?").replace("','", "?"), parameterized);
        assertEquals(parameterized, parse(parameterized).toString());

        SchemaStatVisitor visitor = SQLUtils.createSchemaStatVisitor(DbType.hive);
        stmt.accept(visitor);
        assertEquals(1, visitor.getTables().size());
        assertTrue(visitor.containsTable("tmp.src"));
    }

    @Test
    public void testLocalDirectory() {
        String sql = "insert overwrite local directory '/tmp/out'\nselect *\nfrom src";
        assertEquals(sql, SQLUtils.toSQLString(parse(sql), DbType.hive, SQLUtils.DEFAULT_LCASE_FORMAT_OPTION));
        String serde = "INSERT OVERWRITE DIRECTORY '/tmp/out'\nROW FORMAT\n\tSERDE 'org.example.Serde'\nSELECT *\nFROM src";
        assertEquals(serde, parse(serde).toString());
    }

    @Test
    public void testTableNamedDirectory() {
        assertEquals("INSERT OVERWRITE TABLE directory\nSELECT *\nFROM src",
                parse("insert overwrite directory select * from src").toString());
    }

    private static HiveInsertStatement parse(String sql) {
        return (HiveInsertStatement) SQLUtils.parseSingleStatement(sql, DbType.hive);
    }
}
