package com.alibaba.druid.bvt.sql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SchemaStatVisitorLogicalGroupTest {
    @Test
    public void whereColumnsInLongGroups() {
        for (String operator : new String[]{" AND ", " OR "}) {
            StringBuilder sql = new StringBuilder("SELECT id FROM t WHERE f0 = 0");
            for (int i = 1; i < 256; i++) {
                sql.append(operator).append("f").append(i).append(" = ").append(i);
            }
            SchemaStatVisitor visitor = visit(sql.toString());
            assertEquals(256, visitor.getConditions().size());
            for (int i = 0; i < 256; i++) {
                assertTrue(visitor.getColumn("t", "f" + i).isWhere(), operator + i);
            }
            assertFalse(visitor.getColumn("t", "id").isWhere());
        }
    }

    @Test
    public void selectWithRightNestedOr() {
        StringBuilder sql = new StringBuilder("SELECT CASE WHEN f0 = 0 OR (f1 = 1");
        for (int i = 2; i < 256; i++) {
            sql.append(" OR f").append(i).append(" = ").append(i);
        }
        sql.append(") THEN 1 ELSE 0 END FROM t");

        SchemaStatVisitor visitor = visit(sql.toString());
        assertTrue(visitor.getColumn("t", "f1").isSelect());
        assertFalse(visitor.getColumn("t", "f1").isWhere());
    }

    @Test
    public void joinAndHavingKeepTheirOwnColumns() {
        StringBuilder sql = new StringBuilder("SELECT t.id FROM t JOIN u ON t.id = u.tid");
        for (int i = 0; i < 120; i++) {
            sql.append(" AND u.x <> ").append(i);
        }
        sql.append(" GROUP BY t.id HAVING t.id > 1");
        for (int i = 0; i < 120; i++) {
            sql.append(" OR MAX(t.y) = ").append(i);
        }

        SchemaStatVisitor visitor = visit(sql.toString());
        assertTrue(visitor.getColumn("u", "tid").isJoin());
        assertTrue(visitor.getColumn("t", "id").isJoin());
        assertTrue(visitor.getColumn("t", "id").isHaving());
        assertTrue(visitor.getColumn("t", "y").isHaving());
        assertFalse(visitor.getColumn("u", "tid").isHaving());
        assertFalse(visitor.getColumn("t", "y").isJoin());
    }

    @Test
    public void nestedGroupsKeepQueryBoundaries() {
        StringBuilder sql = new StringBuilder("SELECT t.id FROM t WHERE (t.a = 1 OR t.b = 2 OR t.c = 3)");
        sql.append(" AND t.id IN (SELECT u.id FROM u WHERE u.flag = 1)");
        for (int i = 0; i < 120; i++) {
            sql.append(" AND t.x <> ").append(i);
        }

        SchemaStatVisitor visitor = visit(sql.toString());
        assertTrue(visitor.getColumn("t", "a").isWhere());
        assertTrue(visitor.getColumn("t", "id").isWhere());
        assertTrue(visitor.getColumn("u", "flag").isWhere());
        assertTrue(visitor.getColumn("u", "id").isSelect());
        assertFalse(visitor.getColumn("u", "id").isWhere());
    }

    private SchemaStatVisitor visit(String sql) {
        SchemaStatVisitor visitor = SQLUtils.createSchemaStatVisitor(DbType.mysql);
        SQLUtils.parseSingleStatement(sql, DbType.mysql).accept(visitor);
        return visitor;
    }
}
