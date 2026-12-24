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
package com.alibaba.druid.bvt.jmx;

import com.alibaba.druid.pool.DruidDataSource;
import org.junit.jupiter.api.Test;

import javax.management.MBeanServer;
import javax.management.MBeanServerFactory;
import javax.management.ObjectName;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DataSourceTimeoutMBeanTest {
    @Test
    public void testTimeoutAttributes() throws Exception {
        MBeanServer mbeanServer = MBeanServerFactory.newMBeanServer();
        ObjectName objectName = new ObjectName("com.alibaba.druid:type=DruidDataSource,id=timeoutTest");

        try (DruidDataSource dataSource = new DruidDataSource()) {
            dataSource.setConnectTimeout(1000);
            dataSource.setSocketTimeout(2000);

            mbeanServer.registerMBean(dataSource, objectName);
            try {
                assertEquals(1000, mbeanServer.getAttribute(objectName, "ConnectTimeout"));
                assertEquals(2000, mbeanServer.getAttribute(objectName, "SocketTimeout"));
            } finally {
                mbeanServer.unregisterMBean(objectName);
            }
        }
    }
}
