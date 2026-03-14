package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Notification;
import com.hotelshare.mapper.NotificationMapper;
import com.hotelshare.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public void sendNotification(Integer userId, Integer type, String title, String content, Integer relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setIsRead(0);
        
        save(notification);
        
        if (messagingTemplate != null) {
            messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                notification
            );
        }
    }

    @Override
    public List<Notification> getUserNotifications(Integer userId) {
        return notificationMapper.selectByUserId(userId);
    }

    @Override
    public int getUnreadCount(Integer userId) {
        return notificationMapper.countUnread(userId);
    }

    @Override
    public void markAsRead(Integer notificationId) {
        notificationMapper.markAsRead(notificationId);
    }

    @Override
    public void markAllAsRead(Integer userId) {
        notificationMapper.markAllAsRead(userId);
    }

    @Override
    public PageResult<Notification> getNotificationPage(Integer userId, Long current, Long size, Boolean unreadOnly) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        
        if (unreadOnly != null && unreadOnly) {
            wrapper.eq(Notification::getIsRead, 0);
        }
        
        wrapper.orderByDesc(Notification::getCreateTime);
        
        Page<Notification> page = new Page<>(current, size);
        Page<Notification> result = page(page, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
}
