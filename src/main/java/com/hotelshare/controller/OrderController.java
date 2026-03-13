package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.OrderCreateDTO;
import com.hotelshare.entity.Order;
import com.hotelshare.entity.ShareMatch;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.service.OrderService;
import com.hotelshare.service.ShareMatchService;
import com.hotelshare.service.ShareRequestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ShareMatchService shareMatchService;

    @Autowired
    private ShareRequestService shareRequestService;

    @PostMapping("/create")
    public Result<Order> createOrder(@Valid @RequestBody OrderCreateDTO createDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        ShareMatch match = shareMatchService.getById(createDTO.getMatchId());
        if (match == null) {
            return Result.error("匹配记录不存在");
        }

        // 验证匹配是否已确认
        if (match.getStatus() != 1) {
            return Result.error("匹配尚未确认，无法创建订单");
        }

        ShareRequest shareRequest = shareRequestService.getById(match.getRequestId());
        if (shareRequest == null) {
            return Result.error("拼房请求不存在");
        }

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setRoomId(shareRequest.getRoomId());
        order.setCheckInDate(shareRequest.getCheckInDate());
        order.setCheckOutDate(shareRequest.getCheckOutDate());
        // 计算总价（这里简化处理，实际应该从房间价格计算）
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
        Integer userId = (Integer) request.getAttribute("userId");

        PageResult<Order> result = orderService.getOrderPage(userId, current, size, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }

        // 验证是否是当前用户的订单
        if (!order.getUserId().equals(userId)) {
            return Result.error("无权查看此订单");
        }

        return Result.success(order);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }

        // 验证是否是当前用户的订单
        if (!order.getUserId().equals(userId)) {
            return Result.error("无权操作此订单");
        }

        // 只能取消待支付或已支付的订单
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            return Result.error("当前订单状态无法取消");
        }

        order.setStatus(4); // 已取消
        boolean updated = orderService.updateById(order);

        return updated ? Result.success() : Result.error("取消订单失败");
    }

    @GetMapping("/history")
    public Result<List<Order>> getOrderHistory(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        List<Order> history = orderService.getCompletedOrders(userId);
        return Result.success(history);
    }
}
