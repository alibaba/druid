package com.alibaba.druid.bvt.sql.doris.issues;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.expr.SQLAllColumnExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.parser.ParserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class Issue6350 {
    @Test
    public void insertOverwritePartitionStar() {
        String sql = "insert overwrite table t partition(*) select * from src";
        SQLInsertStatement insert = assertInstanceOf(SQLInsertStatement.class,
                SQLUtils.parseSingleStatement(sql, DbType.doris));

        assertEquals(1, insert.getPartitions().size());
        SQLAssignItem partition = insert.getPartitions().get(0);
        assertInstanceOf(SQLAllColumnExpr.class, partition.getTarget());
        assertNull(partition.getValue());
        assertEquals("INSERT OVERWRITE TABLE t PARTITION (*)\nSELECT *\nFROM src", insert.toString());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "doris     | INSERT OVERWRITE TABLE t PARTITION(*, p1) SELECT id FROM src",
            "doris     | INSERT OVERWRITE TABLE t PARTITION(p1, *) SELECT id FROM src",
            "doris     | INSERT INTO t PARTITION(*) SELECT id FROM src",
            "doris     | UPSERT OVERWRITE TABLE t PARTITION(*) SELECT id FROM src",
            "starrocks | INSERT OVERWRITE t PARTITION(*) SELECT id FROM src",
            "oracle    | INSERT INTO t PARTITION(*) SELECT id FROM src"
    })
    public void rejectPartitionStarOutsideDorisOverwrite(DbType dbType, String sql) {
        assertThrows(ParserException.class, () -> SQLUtils.parseSingleStatement(sql, dbType));
    }
}
