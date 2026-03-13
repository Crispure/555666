package com.hotelshare.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/db")
    public String testDbConnection() {
        try {
            String sql = "SELECT 1 AS test";
            List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
            if (!result.isEmpty()) {
                return "数据库连接正常！";
            } else {
                return "数据库连接失败！";
            }
        } catch (RuntimeException e) {
            return "数据库连接错误: " + e.getMessage();
        }
    }

    @GetMapping("/hotel")
    public String testHotelTable() {
        try {
            String sql = "SELECT COUNT(*) AS count FROM Hotel";
            Map<String, Object> result = jdbcTemplate.queryForMap(sql);
            return "酒店表有 " + result.get("count") + " 条记录";
        } catch (RuntimeException e) {
            return "酒店表查询错误: " + e.getMessage();
        }
    }
}