package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Order;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    PageResult<Order> getOrderPage(Integer userId, Long current, Long size, Integer status);
    PageResult<Order> getAllOrderPage(Long current, Long size, Integer status);
    List<Order> getCompletedOrders(Integer userId);
    Map<String, Object> getRevenueStats();
}
