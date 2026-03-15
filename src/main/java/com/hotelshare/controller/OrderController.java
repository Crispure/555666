package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.OrderCreateDTO;
import com.hotelshare.dto.PaymentRequestDTO;
import com.hotelshare.dto.RefundRequestDTO;
import com.hotelshare.entity.Order;
import com.hotelshare.entity.PaymentRecord;
import com.hotelshare.entity.RefundRecord;
import com.hotelshare.entity.ShareMatch;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ShareMatchService shareMatchService;

    @Autowired
    private ShareRequestService shareRequestService;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private RefundService refundService;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }

    @PostMapping("/create")
    public Result<Order> createOrder(@Valid @RequestBody OrderCreateDTO createDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        ShareMatch match = shareMatchService.getById(createDTO.getMatchId());
        if (match == null) {
            return Result.error("匹配记录不存在");
        }

        if (match.getStatus() != 1) {
            return Result.error("匹配尚未确认，无法创建订单");
        }

        ShareRequest shareRequest = shareRequestService.getById(match.getRequestId());
        if (shareRequest == null) {
            return Result.error("拼房请求不存在");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setRoomId(shareRequest.getRoomId());
        order.setCheckInDate(shareRequest.getCheckInDate());
        order.setCheckOutDate(shareRequest.getCheckOutDate());
        order.setTotalPrice(new BigDecimal("500.00"));
        order.setStatus(0);

        boolean saved = orderService.save(order);
        if (!saved) {
            return Result.error("创建订单失败");
        }

        return Result.success(order);
    }

    @GetMapping("/list")
    public Result<PageResult<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        PageResult<Order> result = orderService.getOrderPage(userId, current, size, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            return Result.error("无权查看此订单");
        }

        return Result.success(order);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            return Result.error("无权操作此订单");
        }

        if (order.getStatus() != 0 && order.getStatus() != 1) {
            return Result.error("当前订单状态无法取消");
        }

        order.setStatus(4);
        boolean updated = orderService.updateById(order);

        return updated ? Result.success() : Result.error("取消订单失败");
    }

    @GetMapping("/history")
    public Result<List<Order>> getOrderHistory(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        List<Order> history = orderService.getCompletedOrders(userId);
        return Result.success(history);
    }
    
    @PostMapping("/pay")
    public Result<Map<String, Object>> createPayment(@RequestBody @Valid PaymentRequestDTO dto, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        try {
            Map<String, Object> result = paymentService.createPayment(dto.getOrderId(), userId, dto.getPaymentMethod());
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/payment/callback")
    public Result<Void> paymentCallback(
            @RequestParam String paymentNo,
            @RequestParam String transactionId,
            @RequestParam boolean success,
            @RequestParam(required = false) String failReason) {
        
        boolean result = paymentService.handlePaymentCallback(paymentNo, transactionId, success, failReason);
        return result ? Result.success() : Result.error("处理支付回调失败");
    }
    
    @GetMapping("/{orderId}/payment")
    public Result<PaymentRecord> getPaymentInfo(@PathVariable Integer orderId) {
        PaymentRecord record = paymentService.getPaymentByOrderId(orderId);
        if (record == null) {
            return Result.error("支付记录不存在");
        }
        return Result.success(record);
    }
    
    @PostMapping("/refund")
    public Result<Map<String, Object>> applyRefund(@RequestBody @Valid RefundRequestDTO dto, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        try {
            Map<String, Object> result = refundService.applyRefund(dto.getOrderId(), userId, dto.getRefundReason());
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/refund/callback")
    public Result<Void> refundCallback(
            @RequestParam String refundNo,
            @RequestParam boolean success,
            @RequestParam(required = false) String handleResult) {
        
        boolean result = refundService.handleRefundCallback(refundNo, success, handleResult);
        return result ? Result.success() : Result.error("处理退款回调失败");
    }
    
    @GetMapping("/refund/list")
    public Result<PageResult<RefundRecord>> getRefundList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        
        PageResult<RefundRecord> result = refundService.getRefundList(status, current, size);
        return Result.success(result);
    }
}
