package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.dto.ContactHandleDTO;
import com.hotelshare.dto.ContactRequestDTO;
import com.hotelshare.entity.ContactRequest;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.entity.User;
import com.hotelshare.service.ContactRequestService;
import com.hotelshare.service.NotificationService;
import com.hotelshare.service.ShareRequestService;
import com.hotelshare.service.UserService;
import com.hotelshare.util.EncryptionUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    @Autowired
    private ContactRequestService contactRequestService;

    @Autowired
    private ShareRequestService shareRequestService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }

    @PostMapping("/send")
    public Result<Void> sendContactRequest(@Valid @RequestBody ContactRequestDTO requestDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        ShareRequest shareRequest = shareRequestService.getById(requestDTO.getRequestId());
        if (shareRequest == null) {
            return Result.error("拼房请求不存在");
        }
        
        if (shareRequest.getUserId().equals(userId)) {
            return Result.error("不能联系自己发布的拼房需求");
        }
        
        if (contactRequestService.hasContacted(requestDTO.getRequestId(), userId)) {
            return Result.error("您已经联系过该拼房需求");
        }
        
        ContactRequest contactRequest = new ContactRequest();
        contactRequest.setRequestId(requestDTO.getRequestId());
        contactRequest.setUserId(userId);
        contactRequest.setMessage(requestDTO.getMessage());
        
        if (requestDTO.getContactInfo() != null && !requestDTO.getContactInfo().isEmpty()) {
            contactRequest.setContactInfoEncrypted(EncryptionUtil.encrypt(requestDTO.getContactInfo()));
            contactRequest.setContactInfo("******");
        }
        
        contactRequest.setStatus(0);
        
        boolean saved = contactRequestService.save(contactRequest);
        
        if (saved) {
            if (shareRequest != null) {
                User sender = userService.getById(userId);
                String senderName = sender != null ? sender.getUsername() : "用户";
                
                notificationService.sendNotification(
                    shareRequest.getUserId(),
                    1,
                    "新的联系请求",
                    senderName + "想联系您的拼房需求：" + requestDTO.getMessage().substring(0, Math.min(50, requestDTO.getMessage().length())),
                    contactRequest.getContactId()
                );
            }
        }
        
        return saved ? Result.success() : Result.error("发送联系请求失败");
    }

    @GetMapping("/received")
    public Result<List<Map<String, Object>>> getReceivedContacts(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        List<Map<String, Object>> contacts = contactRequestService.getReceivedContacts(userId);
        return Result.success(contacts);
    }

    @GetMapping("/sent")
    public Result<List<Map<String, Object>>> getSentContacts(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        List<Map<String, Object>> contacts = contactRequestService.getSentContacts(userId);
        return Result.success(contacts);
    }

    @PutMapping("/{contactId}/handle")
    public Result<Void> handleContactRequest(
            @PathVariable Integer contactId,
            @Valid @RequestBody ContactHandleDTO handleDTO,
            HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        ContactRequest contactRequest = contactRequestService.getById(contactId);
        if (contactRequest == null) {
            return Result.error("联系请求不存在");
        }
        
        ShareRequest shareRequest = shareRequestService.getById(contactRequest.getRequestId());
        if (shareRequest == null || !shareRequest.getUserId().equals(userId)) {
            return Result.error("无权处理此联系请求");
        }
        
        contactRequest.setStatus(handleDTO.getStatus());
        boolean updated = contactRequestService.updateById(contactRequest);
        
        if (updated) {
            User owner = userService.getById(userId);
            String ownerName = owner != null ? owner.getUsername() : "用户";
            String statusText = handleDTO.getStatus() == 1 ? "已接受" : "已拒绝";
            
            notificationService.sendNotification(
                contactRequest.getUserId(),
                2,
                "联系请求处理结果",
                ownerName + statusText + "了您的联系请求",
                contactRequest.getContactId()
            );
        }
        
        return updated ? Result.success() : Result.error("处理失败");
    }
}
