package com.hotelshare.service;

import java.util.Map;

public interface AdminStatsService {
    Map<String, Object> getDashboardStats();
    Map<String, Object> getUserStats();
    Map<String, Object> getOrderStats();
    Map<String, Object> getRevenueStats(String startDate, String endDate);
    Map<String, Object> getPostStats();
}
