package com.alibaba.druid.bvt.sql.schemaStat;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.parser.SQLParserUtils;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * dml cte (update ... returning) + insert ... select, the canonical postgresql upsert pattern before 9.5.
 * SchemaStatVisitor.unwrapExpr should not throw NPE on the dml cte entry,
 * and resolve the output column from the RETURNING clause.
 */
public class SchemaStatTest24 {
    @Test
    public void test_with_update_returning_cte() throws Exception {
        String sql = "with upsert as (\n" +
                "  update kbc7 set aaz920 = b.aaz920\n" +
                "  from (SELECT ? AS bke139, ? AS aaz920, '0' AS aaa131, now() AS aae036) b\n" +
                "  where kbc7.bke139 = b.bke139\n" +
                "  returning kbc7.bke139\n" +
                ")\n" +
                "insert into kbc7\n" +
                "select * from (SELECT ? AS bke139, ? AS aaz920, '0' AS aaa131, now() AS aae036 FROM dual) b\n" +
                "where not exists (select 1 from upsert t where b.bke139 = t.bke139)";

        SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, DbType.postgresql);
        SQLStatement stmt = parser.parseStatementList().get(0);

        SchemaStatVisitor statVisitor = SQLUtils.createSchemaStatVisitor(DbType.postgresql);
        stmt.accept(statVisitor);

        System.out.println("Tables : " + statVisitor.getTables());
        System.out.println("columns : " + statVisitor.getColumns());

        assertTrue(statVisitor.containsTable("kbc7"));
        assertTrue(statVisitor.containsColumn("kbc7", "bke139"));
        assertTrue(statVisitor.containsColumn("kbc7", "aaz920"));
    }

    @Test
    public void test_select_cte_no_regression() throws Exception {
        String sql = "with cte as (select id, name from t1 where id = ?)\n" +
                "select cte.id, cte.name from cte where cte.name = ?";

        SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, DbType.postgresql);
        SQLStatement stmt = parser.parseStatementList().get(0);

        SchemaStatVisitor statVisitor = SQLUtils.createSchemaStatVisitor(DbType.postgresql);
        stmt.accept(statVisitor);

        System.out.println("Tables : " + statVisitor.getTables());
        System.out.println("columns : " + statVisitor.getColumns());

        assertTrue(statVisitor.containsTable("t1"));
        assertTrue(statVisitor.containsColumn("t1", "id"));
        assertTrue(statVisitor.containsColumn("t1", "name"));
    }
}
