package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.PaymentRecord;

import java.util.Map;

public interface PaymentService extends IService<PaymentRecord> {
    Map<String, Object> createPayment(Integer orderId, Integer userId, String paymentMethod);
    boolean handlePaymentCallback(String paymentNo, String transactionId, boolean success, String failReason);
    PaymentRecord getPaymentByOrderId(Integer orderId);
}
