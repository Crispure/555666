package com.hotelshare.service.impl;

import com.hotelshare.service.AdminStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AdminStatsServiceImpl implements AdminStatsService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Integer totalUsers = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [User]", Integer.class);
        stats.put("totalUsers", totalUsers);
        
        Integer totalHotels = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Hotel", Integer.class);
        stats.put("totalHotels", totalHotels);
        
        Integer totalRooms = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Room", Integer.class);
        stats.put("totalRooms", totalRooms);
        
        Integer totalOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order]", Integer.class);
        stats.put("totalOrders", totalOrders);
        
        Double totalRevenue = jdbcTemplate.queryForObject(
            "SELECT ISNULL(SUM(total_price), 0) FROM [Order] WHERE status = 1", Double.class);
        stats.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        
        Integer totalPosts = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM SharePost", Integer.class);
        stats.put("totalPosts", totalPosts);
        
        Integer pendingReports = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Report WHERE status = 0", Integer.class);
        stats.put("pendingReports", pendingReports);
        
        Integer todayUsers = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [User] WHERE CAST(create_time AS DATE) = CAST(GETDATE() AS DATE)", Integer.class);
        stats.put("todayUsers", todayUsers != null ? todayUsers : 0);
        
        Integer todayOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order] WHERE CAST(create_time AS DATE) = CAST(GETDATE() AS DATE)", Integer.class);
        stats.put("todayOrders", todayOrders != null ? todayOrders : 0);
        
        return stats;
    }

    @Override
    public Map<String, Object> getUserStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Integer totalUsers = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [User]", Integer.class);
        stats.put("totalUsers", totalUsers);
        
        Integer activeUsers = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [User] WHERE status = 1", Integer.class);
        stats.put("activeUsers", activeUsers);
        
        Integer adminUsers = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [User] WHERE role = 1", Integer.class);
        stats.put("adminUsers", adminUsers);
        
        List<Map<String, Object>> dailyNewUsers = jdbcTemplate.query(
            "SELECT CAST(create_time AS DATE) as date, COUNT(*) as count " +
            "FROM [User] " +
            "WHERE create_time >= DATEADD(day, -7, GETDATE()) " +
            "GROUP BY CAST(create_time AS DATE) " +
            "ORDER BY date DESC",
            (rs, rowNum) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("date", rs.getDate("date").toString());
                map.put("count", rs.getInt("count"));
                return map;
            });
        stats.put("dailyNewUsers", dailyNewUsers);
        
        return stats;
    }

    @Override
    public Map<String, Object> getOrderStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Integer totalOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order]", Integer.class);
        stats.put("totalOrders", totalOrders);
        
        Integer pendingOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order] WHERE status = 0", Integer.class);
        stats.put("pendingOrders", pendingOrders);
        
        Integer paidOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order] WHERE status = 1", Integer.class);
        stats.put("paidOrders", paidOrders);
        
        Integer refundedOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order] WHERE status = 2", Integer.class);
        stats.put("refundedOrders", refundedOrders);
        
        Integer cancelledOrders = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM [Order] WHERE status = 4", Integer.class);
        stats.put("cancelledOrders", cancelledOrders);
        
        Double totalRevenue = jdbcTemplate.queryForObject(
            "SELECT ISNULL(SUM(total_price), 0) FROM [Order] WHERE status = 1", Double.class);
        stats.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        
        return stats;
    }

    @Override
    public Map<String, Object> getRevenueStats(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        String whereClause = "";
        if (startDate != null && endDate != null) {
            whereClause = " AND create_time BETWEEN '" + startDate + "' AND '" + endDate + " 23:59:59'";
        }
        
        Double totalRevenue = jdbcTemplate.queryForObject(
            "SELECT ISNULL(SUM(total_price), 0) FROM [Order] WHERE status = 1" + whereClause, Double.class);
        stats.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        
        List<Map<String, Object>> dailyRevenue = jdbcTemplate.query(
            "SELECT CAST(create_time AS DATE) as date, SUM(total_price) as revenue " +
            "FROM [Order] " +
            "WHERE status = 1 " + whereClause + " " +
            "GROUP BY CAST(create_time AS DATE) " +
            "ORDER BY date DESC",
            (rs, rowNum) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("date", rs.getDate("date").toString());
                map.put("revenue", rs.getDouble("revenue"));
                return map;
            });
        stats.put("dailyRevenue", dailyRevenue);
        
        return stats;
    }

    @Override
    public Map<String, Object> getPostStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Integer totalPosts = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM SharePost", Integer.class);
        stats.put("totalPosts", totalPosts);
        
        Integer activePosts = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM SharePost WHERE status = 1", Integer.class);
        stats.put("activePosts", activePosts);
        
        Integer totalViews = jdbcTemplate.queryForObject(
            "SELECT ISNULL(SUM(view_count), 0) FROM SharePost", Integer.class);
        stats.put("totalViews", totalViews != null ? totalViews : 0);
        
        Integer totalLikes = jdbcTemplate.queryForObject(
            "SELECT ISNULL(SUM(like_count), 0) FROM SharePost", Integer.class);
        stats.put("totalLikes", totalLikes != null ? totalLikes : 0);
        
        Integer totalComments = jdbcTemplate.queryForObject(
            "SELECT ISNULL(SUM(comment_count), 0) FROM SharePost", Integer.class);
        stats.put("totalComments", totalComments != null ? totalComments : 0);
        
        List<Map<String, Object>> dailyPosts = jdbcTemplate.query(
            "SELECT CAST(create_time AS DATE) as date, COUNT(*) as count " +
            "FROM SharePost " +
            "WHERE create_time >= DATEADD(day, -7, GETDATE()) " +
            "GROUP BY CAST(create_time AS DATE) " +
            "ORDER BY date DESC",
            (rs, rowNum) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("date", rs.getDate("date").toString());
                map.put("count", rs.getInt("count"));
                return map;
            });
        stats.put("dailyPosts", dailyPosts);
        
        return stats;
    }
}
