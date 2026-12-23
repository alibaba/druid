package com.alibaba.druid.bvt.sql.sqlserver;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue5860Test {
    @Test
    public void spatialPredicate() {
        String formatted = SQLUtils.parseSingleStatement("select * from t where geometry::Point(vs.longitude, vs.latitude, 4326).STWithin(m.region) = 1", DbType.sqlserver).toString();
        assertTrue(formatted.contains("geometry::Point(vs.longitude, vs.latitude, 4326).STWithin(m.region) = 1"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void staticCall() {
        String formatted = SQLUtils.parseSingleStatement("select geography::Point(?, ?, 4326)", DbType.sqlserver).toString();
        assertEquals("SELECT geography::Point(?, ?, 4326)", formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void ordinaryMethod() {
        String formatted = SQLUtils.parseSingleStatement("select shape.STArea() from t", DbType.sqlserver).toString();
        assertTrue(formatted.contains("shape.STArea()"), formatted);
        assertEquals(formatted, SQLUtils.parseSingleStatement(formatted, DbType.sqlserver).toString());
    }

    @Test
    public void missingMethod() {
        assertThrows(com.alibaba.druid.sql.parser.ParserException.class, () -> SQLUtils.parseSingleStatement("select geometry:: from t", DbType.sqlserver));
    }
}
