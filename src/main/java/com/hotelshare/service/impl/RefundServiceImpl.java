package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Order;
import com.hotelshare.entity.RefundRecord;
import com.hotelshare.mapper.OrderMapper;
import com.hotelshare.mapper.RefundRecordMapper;
import com.hotelshare.service.NotificationService;
import com.hotelshare.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class RefundServiceImpl extends ServiceImpl<RefundRecordMapper, RefundRecord> implements RefundService {

    @Autowired
    private RefundRecordMapper refundRecordMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public Map<String, Object> applyRefund(Integer orderId, Integer userId, String refundReason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不允许退款");
        }
        
        String refundNo = "REF" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        RefundRecord record = new RefundRecord();
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setRefundNo(refundNo);
        record.setRefundAmount(order.getTotalPrice());
        record.setRefundReason(refundReason);
        record.setStatus(0);
        record.setCreateTime(new Date());
        
        save(record);
        
        order.setStatus(3);
        order.setRefundReason(refundReason);
        order.setRefundTime(new Date());
        order.setUpdateTime(new Date());
        orderMapper.updateById(order);
        
        Map<String, Object> result = new HashMap<>();
        result.put("refundNo", refundNo);
        result.put("refundAmount", order.getTotalPrice());
        result.put("status", 0);
        
        return result;
    }

    @Override
    @Transactional
    public boolean handleRefundCallback(String refundNo, boolean success, String handleResult) {
        LambdaQueryWrapper<RefundRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RefundRecord::getRefundNo, refundNo);
        RefundRecord record = getOne(wrapper);
        
        if (record == null) {
            return false;
        }
        
        if (success) {
            record.setStatus(1);
            
            Order order = orderMapper.selectById(record.getOrderId());
            if (order != null) {
                order.setStatus(2);
                order.setUpdateTime(new Date());
                orderMapper.updateById(order);
                
                notificationService.sendNotification(
                    order.getUserId(),
                    2,
                    "退款成功",
                    "您的订单 #" + order.getOrderId() + " 退款成功，金额：" + record.getRefundAmount() + "元已原路返回",
                    order.getOrderId()
                );
            }
        } else {
            record.setStatus(2);
            
            Order order = orderMapper.selectById(record.getOrderId());
            if (order != null) {
                order.setStatus(1);
                order.setUpdateTime(new Date());
                orderMapper.updateById(order);
            }
        }
        
        record.setHandleResult(handleResult);
        record.setHandleTime(new Date());
        
        return updateById(record);
    }

    @Override
    public PageResult<RefundRecord> getRefundList(Integer status, Long current, Long size) {
        Page<RefundRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<RefundRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(RefundRecord::getStatus, status);
        }
        wrapper.orderByDesc(RefundRecord::getCreateTime);
        
        Page<RefundRecord> refundPage = page(page, wrapper);
        return new PageResult<>(refundPage.getRecords(), refundPage.getTotal(), current, size);
    }
}
