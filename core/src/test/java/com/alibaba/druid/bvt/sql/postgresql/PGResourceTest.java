package com.alibaba.druid.bvt.sql.postgresql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.bvt.sql.SQLResourceTest;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGSelectQueryBlock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PGResourceTest extends SQLResourceTest {
    public PGResourceTest() {
        super(DbType.postgresql);
    }

    @Test
    public void test() throws Exception {
        fileTest(0, 999, i -> "bvt/parser/postgresql/" + i + ".txt");
    }

    @Test
    public void testFetchWithTiesRoundTripAndClone() {
        String sql = "select id, score from rankings order by score desc fetch first 3 rows with ties for share";
        SQLStatement statement = SQLUtils.parseSingleStatement(sql, DbType.postgresql);
        String formatted = SQLUtils.toSQLString(statement, DbType.postgresql);
        SQLStatement reparsed = SQLUtils.parseSingleStatement(formatted, DbType.postgresql);

        assertEquals(formatted, SQLUtils.toSQLString(reparsed, DbType.postgresql));
        assertEquals(formatted, SQLUtils.toSQLString(statement.clone(), DbType.postgresql));
    }

    @Test
    public void testCloneWithNullableDistinctOnAndExplicitDialect() {
        PGSelectQueryBlock query = new PGSelectQueryBlock();
        query.setDistinctOn(null);
        query.setDbType(DbType.gaussdb);

        PGSelectQueryBlock copy = query.clone();
        assertNull(copy.getDistinctOn());
        assertEquals(DbType.gaussdb, copy.getDbType());
    }
}
