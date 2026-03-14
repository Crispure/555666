package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.DemandMessage;
import com.hotelshare.mapper.DemandMessageMapper;
import com.hotelshare.service.DemandMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DemandMessageServiceImpl extends ServiceImpl<DemandMessageMapper, DemandMessage> implements DemandMessageService {
    
    @Autowired
    private DemandMessageMapper messageMapper;
    
    @Override
    public List<DemandMessage> getMessagesByDemandId(Integer demandId) {
        return messageMapper.selectByDemandId(demandId);
    }
    
    @Override
    public DemandMessage sendMessage(Integer demandId, Integer senderId, Integer receiverId, String content) {
        DemandMessage message = new DemandMessage();
        message.setDemandId(demandId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setIsRead(DemandMessage.UNREAD);
        message.setCreateTime(new Date());
        save(message);
        return message;
    }
    
    @Override
    public void markAsRead(Integer messageId) {
        DemandMessage message = getById(messageId);
        if (message != null) {
            message.setIsRead(DemandMessage.READ);
            updateById(message);
        }
    }
    
    @Override
    public void markAllAsRead(Integer demandId, Integer userId) {
        LambdaUpdateWrapper<DemandMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DemandMessage::getDemandId, demandId)
               .eq(DemandMessage::getReceiverId, userId)
               .eq(DemandMessage::getIsRead, DemandMessage.UNREAD)
               .set(DemandMessage::getIsRead, DemandMessage.READ);
        update(wrapper);
    }
    
    @Override
    public int getUnreadCount(Integer demandId, Integer userId) {
        return messageMapper.countUnreadByDemandAndUser(demandId, userId);
    }
}
