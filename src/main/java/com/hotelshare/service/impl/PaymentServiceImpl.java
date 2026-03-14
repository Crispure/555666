package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Order;
import com.hotelshare.entity.PaymentRecord;
import com.hotelshare.entity.RefundRecord;
import com.hotelshare.mapper.OrderMapper;
import com.hotelshare.mapper.PaymentRecordMapper;
import com.hotelshare.mapper.RefundRecordMapper;
import com.hotelshare.service.NotificationService;
import com.hotelshare.service.PaymentService;
import com.hotelshare.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentService {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public Map<String, Object> createPayment(Integer orderId, Integer userId, String paymentMethod) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不允许支付");
        }
        
        String paymentNo = "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        PaymentRecord record = new PaymentRecord();
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setPaymentNo(paymentNo);
        record.setPaymentMethod(paymentMethod);
        record.setAmount(order.getTotalPrice());
        record.setStatus(0);
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        
        save(record);
        
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("amount", order.getTotalPrice());
        result.put("paymentMethod", paymentMethod);
        result.put("orderId", orderId);
        
        return result;
    }

    @Override
    @Transactional
    public boolean handlePaymentCallback(String paymentNo, String transactionId, boolean success, String failReason) {
        PaymentRecord record = paymentRecordMapper.getByPaymentNo(paymentNo);
        if (record == null) {
            return false;
        }
        
        record.setTransactionId(transactionId);
        record.setUpdateTime(new Date());
        
        if (success) {
            record.setStatus(1);
            
            Order order = orderMapper.selectById(record.getOrderId());
            if (order != null) {
                order.setStatus(1);
                order.setPaymentMethod(record.getPaymentMethod());
                order.setPaymentNo(paymentNo);
                order.setPaymentTime(new Date());
                order.setUpdateTime(new Date());
                orderMapper.updateById(order);
                
                notificationService.sendNotification(
                    order.getUserId(),
                    1,
                    "支付成功",
                    "您的订单 #" + order.getOrderId() + " 支付成功，金额：" + order.getTotalPrice() + "元",
                    order.getOrderId()
                );
            }
        } else {
            record.setStatus(2);
            record.setFailReason(failReason);
        }
        
        return updateById(record);
    }

    @Override
    public PaymentRecord getPaymentByOrderId(Integer orderId) {
        return paymentRecordMapper.getByOrderId(orderId);
    }
}
