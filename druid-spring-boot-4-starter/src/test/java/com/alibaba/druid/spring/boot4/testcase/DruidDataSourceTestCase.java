/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.spring.boot4.testcase;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot4.demo.DemoApplication;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationPropertiesBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.cloud.context.properties.ConfigurationPropertiesRebinder;
import org.springframework.context.ApplicationContext;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author lihengming [89921218@qq.com]
 */
@SpringBootTest(classes = DemoApplication.class)
public class DruidDataSourceTestCase {
    @Resource
    private DruidDataSource dataSource;

    @Resource
    private ApplicationContext context;

    @Test
    public void testDataSourceExists() throws Exception {
        assertThat(dataSource).isNotNull();
    }

    @Test
    public void testLivePoolIsNotARefreshTarget() throws Exception {
        // Spring Cloud discovers rebind targets through ConfigurationPropertiesBean.get.
        assertThat(ConfigurationPropertiesBean.get(context, dataSource, "dataSource")).isNull();
        assertThat(dataSource.getDriver()).isNotNull();
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.isValid(1)).isTrue();
        }
    }

    @Test
    public void testUnrelatedRefreshPreservesPhysicalConnectionCreation() throws Exception {
        var rebinder = context.getBean(ConfigurationPropertiesRebinder.class);
        assertThat(rebinder.getBeanNames()).isNotEmpty();
        var driver = dataSource.getDriver();
        assertThat(driver).isNotNull();
        int maxActive = dataSource.getMaxActive();

        context.publishEvent(new EnvironmentChangeEvent(context, Set.of("unrelated.key")));

        assertThat(dataSource.getDriver()).isSameAs(driver);
        assertThat(dataSource.getMaxActive()).isEqualTo(maxActive);
        // Borrowing an idle connection would not exercise the JDBC driver.
        try (var connection = dataSource.createPhysicalConnection().getPhysicalConnection()) {
            assertThat(connection.isValid(1)).isTrue();
        }
    }

    @Test
    public void testDataSourcePropertiesOverridden() throws Exception {
        assertThat(dataSource.getUrl()).isEqualTo("jdbc:h2:file:./demo-db;NON_KEYWORDS=user");
        assertThat(dataSource.getInitialSize()).isEqualTo(2);
        assertThat(dataSource.getMaxActive()).isEqualTo(30);
        assertThat(dataSource.getMinIdle()).isEqualTo(2);
        assertThat(dataSource.getMaxWait()).isEqualTo(1234);
        assertThat(dataSource.isPoolPreparedStatements()).isTrue();
        //assertThat(dataSource.getMaxOpenPreparedStatements()).isEqualTo(5); //Duplicated with following
        assertThat(dataSource.getMaxPoolPreparedStatementPerConnectionSize()).isEqualTo(5);
        assertThat(dataSource.getValidationQuery()).isEqualTo("select 1");
        assertThat(dataSource.getValidationQueryTimeout()).isEqualTo(1);
        assertThat(dataSource.isTestWhileIdle()).isTrue();
        assertThat(dataSource.isTestOnBorrow()).isTrue();
        assertThat(dataSource.isTestOnReturn()).isTrue();
        assertThat(dataSource.getTimeBetweenEvictionRunsMillis()).isEqualTo(10000);
        assertThat(dataSource.getMinEvictableIdleTimeMillis()).isEqualTo(30001);
        assertThat(dataSource.isAsyncCloseConnectionEnable()).isEqualTo(true);
    }
}
