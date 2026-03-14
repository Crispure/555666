package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Order;
import com.hotelshare.mapper.OrderMapper;
import com.hotelshare.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Override
    public PageResult<Order> getOrderPage(Integer userId, Long current, Long size, Integer status) {
        logger.info("[排查日志-Service] getOrderPage参数: userId={}, current={}, size={}, status={}", userId, current, size, status);
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        
        logger.info("[排查日志-Service] 警告: userId为null时，wrapper.eq(Order::getUserId, null)会导致查询条件为 user_id = null，可能查不到数据！");

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = page(new Page<>(current, size), wrapper);
        
        logger.info("[排查日志-Service] 查询结果: total={}, records={}", page.getTotal(), page.getRecords() != null ? page.getRecords().size() : 0);
        
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }

    @Override
    public PageResult<Order> getAllOrderPage(Long current, Long size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = page(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }

    @Override
    public List<Order> getCompletedOrders(Integer userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .eq(Order::getStatus, 3)
                .orderByDesc(Order::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Map<String, Object> getRevenueStats() {
        List<Order> allOrders = list();

        BigDecimal totalRevenue = allOrders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long pendingCount = allOrders.stream().filter(o -> o.getStatus() == 0).count();
        long paidCount = allOrders.stream().filter(o -> o.getStatus() == 1).count();
        long completedCount = allOrders.stream().filter(o -> o.getStatus() == 3).count();
        long cancelledCount = allOrders.stream().filter(o -> o.getStatus() == 4).count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", totalRevenue);
        stats.put("totalOrders", allOrders.size());
        stats.put("pendingCount", pendingCount);
        stats.put("paidCount", paidCount);
        stats.put("completedCount", completedCount);
        stats.put("cancelledCount", cancelledCount);

        return stats;
    }
}
