package com.alibaba.druid.bvt.pool;

import com.alibaba.druid.mock.MockConnection;
import com.alibaba.druid.mock.MockDriver;
import com.alibaba.druid.pool.DruidDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PhysicalConnectionSetupTest {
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

    private void checkSetupFailure(boolean filtered) throws Exception {
        SQLException failure = new SQLException("statement setup failed");
        MockConnection raw = new MockConnection() {
            @Override
            public Statement createStatement() throws SQLException {
                throw failure;
            }
        };
        try (DruidDataSource ds = pool(filtered, raw)) {
            assertSame(failure, assertThrows(SQLException.class, () -> ds.createPhysicalConnection()));
            assertTrue(raw.isClosed());
        } finally {
            raw.close();
        }
    }

    @Test
    public void closesOnSetupFailure() throws Exception {
        checkSetupFailure(false);
    }

    @Test
    public void closesOnFilteredSetupFailure() throws Exception {
        checkSetupFailure(true);
    }

    @Test
    public void successfulSetupKeepsConnectionOpen() throws Exception {
        for (boolean filtered : new boolean[]{false, true}) {
            MockConnection raw = new MockConnection();
            try (DruidDataSource ds = pool(filtered, raw);
                    Connection conn = ds.createPhysicalConnection().getPhysicalConnection()) {
                assertFalse(raw.isClosed());
                assertFalse(conn.isClosed());
            }
            assertTrue(raw.isClosed());
        }
    }
}
