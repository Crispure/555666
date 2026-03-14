package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.DemandMessage;

import java.util.List;

public interface DemandMessageService extends IService<DemandMessage> {
    
    List<DemandMessage> getMessagesByDemandId(Integer demandId);
    
    DemandMessage sendMessage(Integer demandId, Integer senderId, Integer receiverId, String content);
    
    void markAsRead(Integer messageId);
    
    void markAllAsRead(Integer demandId, Integer userId);
    
    int getUnreadCount(Integer demandId, Integer userId);
}
