package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Notification;

import java.util.List;

public interface NotificationService extends IService<Notification> {
    
    void sendNotification(Integer userId, Integer type, String title, String content, Integer relatedId);
    
    List<Notification> getUserNotifications(Integer userId);
    
    int getUnreadCount(Integer userId);
    
    void markAsRead(Integer notificationId);
    
    void markAllAsRead(Integer userId);
    
    PageResult<Notification> getNotificationPage(Integer userId, Long current, Long size, Boolean unreadOnly);
}
