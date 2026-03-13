package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.dto.ContactHandleDTO;
import com.hotelshare.dto.ContactRequestDTO;
import com.hotelshare.entity.ContactRequest;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.service.ContactRequestService;
import com.hotelshare.service.ShareRequestService;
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

    @PostMapping("/send")
    public Result<Void> sendContactRequest(@Valid @RequestBody ContactRequestDTO requestDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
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
        contactRequest.setContactInfo(requestDTO.getContactInfo());
        contactRequest.setStatus(0);
        
        boolean saved = contactRequestService.save(contactRequest);
        return saved ? Result.success() : Result.error("发送联系请求失败");
    }

    @GetMapping("/received")
    public Result<List<Map<String, Object>>> getReceivedContacts(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<Map<String, Object>> contacts = contactRequestService.getReceivedContacts(userId);
        return Result.success(contacts);
    }

    @GetMapping("/sent")
    public Result<List<Map<String, Object>>> getSentContacts(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<Map<String, Object>> contacts = contactRequestService.getSentContacts(userId);
        return Result.success(contacts);
    }

    @PutMapping("/{contactId}/handle")
    public Result<Void> handleContactRequest(
            @PathVariable Integer contactId,
            @Valid @RequestBody ContactHandleDTO handleDTO,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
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
        
        return updated ? Result.success() : Result.error("处理失败");
    }
}
