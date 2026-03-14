package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.RefundRecord;

import java.util.Map;

public interface RefundService extends IService<RefundRecord> {
    Map<String, Object> applyRefund(Integer orderId, Integer userId, String refundReason);
    boolean handleRefundCallback(String refundNo, boolean success, String handleResult);
    PageResult<RefundRecord> getRefundList(Integer status, Long current, Long size);
}
