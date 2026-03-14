package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.entity.DemandMessage;
import com.hotelshare.entity.DemandParticipant;
import com.hotelshare.entity.ShareDemand;
import com.hotelshare.service.DemandMessageService;
import com.hotelshare.service.DemandParticipantService;
import com.hotelshare.service.ShareDemandService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
public class DemandMessageController {
    
    @Autowired
    private DemandMessageService messageService;
    
    @Autowired
    private ShareDemandService demandService;
    
    @Autowired
    private DemandParticipantService participantService;
    
    @GetMapping("/demand/{demandId}")
    public Result<Map<String, Object>> getMessages(
            @PathVariable Integer demandId,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        
        ShareDemand demand = demandService.getById(demandId);
        if (demand == null) {
            return Result.error("需求不存在");
        }
        
        boolean isParticipant = participantService.hasJoined(demandId, userId);
        if (!isParticipant && !demand.getUserId().equals(userId)) {
            return Result.error("您不是该需求的参与者");
        }
        
        List<DemandMessage> messages = messageService.getMessagesByDemandId(demandId);
        
        messageService.markAllAsRead(demandId, userId);
        
        List<DemandParticipant> participants = participantService.getParticipantsByDemandId(demandId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("participants", participants);
        result.put("demand", demand);
        
        return Result.success(result);
    }
    
    @PostMapping("/send")
    public Result<DemandMessage> sendMessage(
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        
        Integer demandId = (Integer) body.get("demandId");
        Integer receiverId = (Integer) body.get("receiverId");
        String content = (String) body.get("content");
        
        if (demandId == null || content == null || content.trim().isEmpty()) {
            return Result.error("参数不完整");
        }
        
        ShareDemand demand = demandService.getById(demandId);
        if (demand == null) {
            return Result.error("需求不存在");
        }
        
        boolean isParticipant = participantService.hasJoined(demandId, userId);
        if (!isParticipant && !demand.getUserId().equals(userId)) {
            return Result.error("您不是该需求的参与者");
        }
        
        if (receiverId == null) {
            List<DemandParticipant> participants = participantService.getParticipantsByDemandId(demandId);
            for (DemandParticipant p : participants) {
                if (!p.getUserId().equals(userId)) {
                    DemandMessage message = messageService.sendMessage(demandId, userId, p.getUserId(), content.trim());
                    return Result.success(message);
                }
            }
            return Result.error("没有其他参与者");
        }
        
        DemandMessage message = messageService.sendMessage(demandId, userId, receiverId, content.trim());
        
        return Result.success(message);
    }
    
    @GetMapping("/unread/{demandId}")
    public Result<Map<String, Object>> getUnreadCount(
            @PathVariable Integer demandId,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        int count = messageService.getUnreadCount(demandId, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        
        return Result.success(result);
    }
}
