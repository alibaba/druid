package com.alibaba.druid.bvt.pool;

import com.alibaba.druid.mock.MockDriver;
import com.alibaba.druid.pool.DruidDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class DriverDeclinedUrlTest {
    private DruidDataSource pool(boolean filtered, Connection connection) throws SQLException {
        DruidDataSource ds = new DruidDataSource();
        ds.setDriver(new MockDriver() {
            @Override
            public Connection connect(String url, Properties info) {
                return connection;
            }
        });
        ds.setUrl("jdbc:mock:setup");
        ds.setTestWhileIdle(false);
        if (filtered) {
            ds.setFilters("stat");
        }
        ds.init();
        return ds;
    }

    @Test
    public void declinedUrlIsSqlException() throws Exception {
        for (boolean filtered : new boolean[]{false, true}) {
            try (DruidDataSource ds = pool(filtered, null)) {
                assertThrows(SQLException.class, () -> ds.createPhysicalConnection());
            }
        }
    }
}
