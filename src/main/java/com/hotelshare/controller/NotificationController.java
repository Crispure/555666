package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.entity.Notification;
import com.hotelshare.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }
    
    @GetMapping("/list")
    public Result<Map<String, Object>> getNotifications(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Boolean unreadOnly,
            HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        PageResult<Notification> pageResult = notificationService.getNotificationPage(userId, current, size, unreadOnly);
        int unreadCount = notificationService.getUnreadCount(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", pageResult.getRecords());
        data.put("total", pageResult.getTotal());
        data.put("current", pageResult.getCurrent());
        data.put("size", pageResult.getSize());
        data.put("unreadCount", unreadCount);
        
        return Result.success(data);
    }
    
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        int count = notificationService.getUnreadCount(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        
        return Result.success(data);
    }
    
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Integer id) {
        notificationService.markAsRead(id);
        return Result.success();
    }
    
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        notificationService.markAllAsRead(userId);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(@PathVariable Integer id) {
        notificationService.removeById(id);
        return Result.success();
    }
}
