package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.ContactRequest;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.entity.User;
import com.hotelshare.mapper.ContactRequestMapper;
import com.hotelshare.service.ContactRequestService;
import com.hotelshare.service.NotificationService;
import com.hotelshare.service.ShareRequestService;
import com.hotelshare.service.UserService;
import com.hotelshare.util.EncryptionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ContactRequestServiceImpl extends ServiceImpl<ContactRequestMapper, ContactRequest> implements ContactRequestService {

    @Autowired
    private ShareRequestService shareRequestService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public List<Map<String, Object>> getReceivedContacts(Integer userId) {
        LambdaQueryWrapper<ShareRequest> requestWrapper = new LambdaQueryWrapper<>();
        requestWrapper.eq(ShareRequest::getUserId, userId);
        List<ShareRequest> userRequests = shareRequestService.list(requestWrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (ShareRequest shareRequest : userRequests) {
            LambdaQueryWrapper<ContactRequest> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ContactRequest::getRequestId, shareRequest.getRequestId());
            wrapper.orderByDesc(ContactRequest::getCreateTime);
            
            List<ContactRequest> contacts = list(wrapper);
            
            for (ContactRequest contact : contacts) {
                User contactUser = userService.getById(contact.getUserId());
                if (contactUser != null) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("contactId", contact.getContactId());
                    item.put("requestId", contact.getRequestId());
                    item.put("userId", contact.getUserId());
                    item.put("username", contactUser.getUsername());
                    item.put("message", contact.getMessage());
                    
                    if (contact.getStatus() == 1 && contact.getContactInfoEncrypted() != null) {
                        try {
                            String decrypted = EncryptionUtil.decrypt(contact.getContactInfoEncrypted());
                            item.put("contactInfo", decrypted);
                            item.put("contactInfoDecrypted", decrypted);
                        } catch (Exception e) {
                            item.put("contactInfo", "******");
                            item.put("contactInfoDecrypted", null);
                        }
                    } else {
                        item.put("contactInfo", "******");
                        item.put("contactInfoDecrypted", null);
                    }
                    
                    item.put("status", contact.getStatus());
                    item.put("createTime", contact.getCreateTime());
                    result.add(item);
                }
            }
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getSentContacts(Integer userId) {
        LambdaQueryWrapper<ContactRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContactRequest::getUserId, userId);
        wrapper.orderByDesc(ContactRequest::getCreateTime);
        
        List<ContactRequest> contacts = list(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (ContactRequest contact : contacts) {
            ShareRequest shareRequest = shareRequestService.getById(contact.getRequestId());
            if (shareRequest != null) {
                User owner = userService.getById(shareRequest.getUserId());
                
                Map<String, Object> item = new HashMap<>();
                item.put("contactId", contact.getContactId());
                item.put("requestId", contact.getRequestId());
                item.put("message", contact.getMessage());
                item.put("status", contact.getStatus());
                item.put("createTime", contact.getCreateTime());
                
                if (owner != null) {
                    item.put("ownerName", owner.getUsername());
                    if (contact.getStatus() == 1) {
                        item.put("ownerContact", owner.getPhone());
                    }
                }
                
                result.add(item);
            }
        }
        
        return result;
    }

    @Override
    public boolean hasContacted(Integer requestId, Integer userId) {
        LambdaQueryWrapper<ContactRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContactRequest::getRequestId, requestId);
        wrapper.eq(ContactRequest::getUserId, userId);
        return count(wrapper) > 0;
    }
}
