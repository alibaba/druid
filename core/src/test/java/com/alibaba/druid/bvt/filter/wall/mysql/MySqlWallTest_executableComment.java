package com.alibaba.druid.bvt.filter.wall.mysql;

import com.alibaba.druid.wall.WallUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MySqlWallTest_executableComment {
    // MySQL executes the content of /*! ... */; it must not hide a column,
    // a condition or a UNION from the wall (issue #6812).
    @Test
    public void test_executable_comment_column() throws Exception {
        assertFalse(WallUtils.isValidateMySql(
                "SELECT /*!50000 salary */ id FROM employee"));
    }

    @Test
    public void test_executable_comment_or() throws Exception {
        assertFalse(WallUtils.isValidateMySql(
                "SELECT id FROM employee WHERE dept_id = 99 /*!50000 OR 1=1*/"));
    }

    @Test
    public void test_executable_comment_union() throws Exception {
        assertFalse(WallUtils.isValidateMySql(
                "SELECT id FROM employee /*!50000 UNION SELECT salary FROM employee*/"));
    }

    @Test
    public void test_executable_comment_comma_column() throws Exception {
        assertFalse(WallUtils.isValidateMySql(
                "SELECT id /*!50000 , salary */ FROM employee"));
    }

    @Test
    public void test_mariadb_executable_comment() throws Exception {
        assertFalse(WallUtils.isValidateMySql(
                "SELECT /*M!100100 salary */ id FROM employee"));
    }

    @Test
    public void test_executable_comment_smuggled_statement() throws Exception {
        assertFalse(WallUtils.isValidateMySql(
                "/*!50000 SELECT salary FROM employee; */ SELECT id FROM employee"));
    }

    // Known hint and mysqldump fragments stay valid.
    @Test
    public void test_white_executable_comments() throws Exception {
        assertTrue(WallUtils.isValidateMySql(
                "SELECT /*! STRAIGHT_JOIN */ col1 FROM table1,table2"));
        assertTrue(WallUtils.isValidateMySql(
                "/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */"));
        assertTrue(WallUtils.isValidateMySql(
                "START TRANSACTION /*!40100 WITH CONSISTENT SNAPSHOT */"));
        assertTrue(WallUtils.isValidateMySql(
                "LOCK TABLES `t` READ /*!32311 LOCAL */"));
        assertTrue(WallUtils.isValidateMySql(
                "SET SQL_QUOTE_SHOW_CREATE=1/*!40102 ,SQL_MODE=concat(@@sql_mode, _utf8 ',NO_KEY_OPTIONS,NO_TABLE_OPTIONS,NO_FIELD_OPTIONS') */"));
    }
}
