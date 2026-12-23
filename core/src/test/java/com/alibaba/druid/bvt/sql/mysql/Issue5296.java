package com.alibaba.druid.bvt.sql.mysql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.MySqlJSONTableExpr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5296 {
    @Test
    public void testClone() {
        String sql = "JSON_TABLE(doc, '$[*]' COLUMNS (id FOR ORDINALITY, n INT PATH '$.n'))";
        MySqlJSONTableExpr original = (MySqlJSONTableExpr) SQLUtils.toSQLExpr(sql, DbType.mysql);
        MySqlJSONTableExpr copy = (MySqlJSONTableExpr) original.clone();
        assertEquals(original.toString(), copy.toString());
        assertNotSame(original.getExpr(), copy.getExpr());
        assertSame(copy, copy.getPath().getParent());
        assertTrue(copy.getColumns().get(0).isOrdinality());
        assertNotSame(original.getColumns().get(1).getDataType(), copy.getColumns().get(1).getDataType());
        copy.getColumns().clear();
        assertEquals(2, original.getColumns().size());
    }

    @Test
    public void testNestedColumn() {
        MySqlJSONTableExpr original = new MySqlJSONTableExpr();
        MySqlJSONTableExpr.Column parent = new MySqlJSONTableExpr.Column();
        MySqlJSONTableExpr.Column child = new MySqlJSONTableExpr.Column();
        child.setExists(true);
        child.setOnError(SQLUtils.toSQLExpr("0", DbType.mysql));
        child.setOnEmpty(SQLUtils.toSQLExpr("1", DbType.mysql));
        parent.addNestedColumn(child);
        original.addColumn(parent);
        MySqlJSONTableExpr copy = (MySqlJSONTableExpr) original.clone();
        MySqlJSONTableExpr.Column nested = copy.getColumns().get(0).getNestedColumns().get(0);
        assertSame(copy.getColumns().get(0), nested.getParent());
        assertSame(parent, child.getParent());
        assertTrue(nested.isExists());
        assertSame(nested, nested.getOnEmpty().getParent());
        assertSame(nested, nested.getOnError().getParent());
    }
}
