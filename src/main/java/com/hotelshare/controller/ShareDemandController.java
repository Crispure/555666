package com.hotelshare.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.ShareDemandCreateDTO;
import com.hotelshare.entity.DemandParticipant;
import com.hotelshare.entity.ShareDemand;
import com.hotelshare.service.CreditService;
import com.hotelshare.service.DemandParticipantService;
import com.hotelshare.service.ShareDemandService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/demand")
public class ShareDemandController {
    
    private static final Logger logger = LoggerFactory.getLogger(ShareDemandController.class);
    
    @Autowired
    private ShareDemandService demandService;
    
    @Autowired
    private DemandParticipantService participantService;
    
    @Autowired
    private CreditService creditService;

    @PostMapping("/create")
    public Result<Map<String, Object>> createDemand(
            @Valid @RequestBody ShareDemandCreateDTO dto,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        logger.info("创建拼房需求 - userId: {}, hotelId: {}", userId, dto.getHotelId());
        
        if (userId == null) {
            logger.warn("userId 为 null，可能未登录或token无效");
            return Result.error("请先登录");
        }
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            int creditScore = creditService.getUserCreditScore(userId);
            logger.warn("用户信用分不足: userId={}, creditScore={}", userId, creditScore);
            return Result.error("您的信用分不足（当前：" + creditScore + "分），无法发布拼房需求");
        }
        
        try {
            ShareDemand demand = demandService.createDemand(dto, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("demandId", demand.getDemandId());
            result.put("status", demand.getStatus());
            result.put("statusText", demand.getStatusText());
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("发布失败：" + e.getMessage());
        }
    }

    @GetMapping("/{demandId}")
    public Result<ShareDemand> getDemandDetail(
            @PathVariable Integer demandId,
            HttpServletRequest request) {
        
        ShareDemand demand = demandService.getDemandDetail(demandId);
        if (demand == null) {
            return Result.error("需求不存在");
        }
        
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId != null) {
            demand.setJoined(participantService.hasJoined(demandId, userId));
        }
        
        List<DemandParticipant> participants = participantService.getParticipantsByDemandId(demandId);
        demand.setParticipants(participants);
        
        return Result.success(demand);
    }

    @GetMapping("/my")
    public Result<List<ShareDemand>> getMyDemands(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<ShareDemand> demands = demandService.getUserDemands(userId);
        return Result.success(demands);
    }
    
    @GetMapping("/joined")
    public Result<List<ShareDemand>> getJoinedDemands(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        logger.info("[排查日志-读取] 用户 {} 请求已加入的需求列表", userId);
        
        List<ShareDemand> demands = participantService.getJoinedDemands(userId);
        
        logger.info("[排查日志-读取] 用户 {} 查到的记录总数: {}", userId, demands != null ? demands.size() : 0);
        if (demands != null && !demands.isEmpty()) {
            for (ShareDemand d : demands) {
                logger.info("[排查日志-读取] demandId={}, status={}, hotelName={}", 
                    d.getDemandId(), d.getStatus(), d.getHotelName());
            }
        }
        
        return Result.success(demands);
    }

    @GetMapping("/searching")
    public Result<List<ShareDemand>> getSearchingDemands() {
        List<ShareDemand> demands = demandService.getSearchingDemands();
        return Result.success(demands);
    }

    @GetMapping("/match")
    public Result<List<ShareDemand>> findMatchingDemands(
            @RequestParam Integer hotelId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkInDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOutDate,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            return Result.error("信用分不足，无法查看匹配");
        }
        
        java.sql.Date sqlCheckInDate = java.sql.Date.valueOf(checkInDate);
        java.sql.Date sqlCheckOutDate = java.sql.Date.valueOf(checkOutDate);
        
        List<ShareDemand> demands = demandService.findMatchingDemands(
                hotelId, sqlCheckInDate, sqlCheckOutDate, userId);
        
        return Result.success(demands);
    }

    @PutMapping("/{demandId}/status")
    public Result<Void> updateStatus(
            @PathVariable Integer demandId,
            @RequestParam Integer status,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        ShareDemand demand = demandService.getById(demandId);
        
        if (demand == null) {
            return Result.error("需求不存在");
        }
        
        if (!demand.getUserId().equals(userId)) {
            return Result.error("无权操作");
        }
        
        boolean success = demandService.updateStatus(demandId, status);
        return success ? Result.success() : Result.error("更新失败");
    }

    @PutMapping("/{demandId}/close")
    public Result<Void> closeDemand(
            @PathVariable Integer demandId,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        boolean success = demandService.closeDemand(demandId, userId);
        
        return success ? Result.success() : Result.error("关闭失败");
    }

    @GetMapping("/search")
    public Result<PageResult<ShareDemand>> searchDemands(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer hotelId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkInDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOutDate,
            @RequestParam(required = false) Integer genderRequirement,
            HttpServletRequest request) {
        
        PageResult<ShareDemand> result = demandService.searchDemands(
                current, size, hotelId, checkInDate, checkOutDate, genderRequirement);
        
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId != null) {
            for (ShareDemand demand : result.getRecords()) {
                demand.setJoined(participantService.hasJoined(demand.getDemandId(), userId));
            }
        }
        
        return Result.success(result);
    }
    
    @PostMapping("/{demandId}/join")
    public Result<Map<String, Object>> joinDemand(
            @PathVariable Integer demandId,
            @RequestBody(required = false) Map<String, String> body,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            int creditScore = creditService.getUserCreditScore(userId);
            return Result.error("您的信用分不足（当前：" + creditScore + "分），无法加入拼房");
        }
        
        try {
            String remark = body != null ? body.get("remark") : null;
            DemandParticipant participant = participantService.joinDemand(demandId, userId, remark);
            
            ShareDemand demand = demandService.getDemandDetail(demandId);
            List<DemandParticipant> participants = participantService.getParticipantsByDemandId(demandId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("participantId", participant.getParticipantId());
            result.put("currentPeople", demand.getCurrentPeople());
            result.put("maxPeople", demand.getMaxPeople());
            result.put("minPeople", demand.getMinPeople());
            result.put("isFull", demand.isFull());
            result.put("status", demand.getStatus());
            result.put("statusText", demand.getStatusText());
            result.put("hotelName", demand.getHotelName());
            result.put("roomType", demand.getRoomType());
            result.put("checkInDate", demand.getCheckInDate());
            result.put("checkOutDate", demand.getCheckOutDate());
            result.put("isMatched", demand.getStatus() == ShareDemand.STATUS_MATCHED);
            result.put("participants", participants);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("加入失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/{demandId}/leave")
    public Result<Void> leaveDemand(
            @PathVariable Integer demandId,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        
        try {
            boolean success = participantService.leaveDemand(demandId, userId);
            return success ? Result.success() : Result.error("退出失败");
        } catch (Exception e) {
            return Result.error("退出失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/{demandId}/participants")
    public Result<List<DemandParticipant>> getParticipants(@PathVariable Integer demandId) {
        List<DemandParticipant> participants = participantService.getParticipantsByDemandId(demandId);
        return Result.success(participants);
    }
    
    @PostMapping("/fix-counts")
    public Result<String> fixParticipantCounts() {
        List<ShareDemand> allDemands = demandService.list();
        int fixed = 0;
        for (ShareDemand demand : allDemands) {
            participantService.updateParticipantCount(demand.getDemandId());
            fixed++;
        }
        return Result.success("已修复 " + fixed + " 条需求的参与人数");
    }
    
    /**
     * 获取需求池列表（广场）
     * 只返回状态为寻找中的需求
     */
    @GetMapping("/pool")
    public Result<PageResult<ShareDemand>> getDemandPool(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer genderRequirement,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletRequest request) {
        
        PageResult<ShareDemand> result = demandService.getDemandPool(
                current, size, keyword, genderRequirement, startDate, endDate);
        
        // 如果用户已登录，标记已加入的需求
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId != null) {
            for (ShareDemand demand : result.getRecords()) {
                demand.setJoined(participantService.hasJoined(demand.getDemandId(), userId));
            }
        }
        
        return Result.success(result);
    }
    
    /**
     * 获取需求详情（包含完整信息）
     */
    @GetMapping("/detail/{demandId}")
    public Result<ShareDemand> getDemandDetail(@PathVariable Integer demandId) {
        ShareDemand demand = demandService.getDemandDetailWithFullInfo(demandId);
        if (demand == null) {
            return Result.error("需求不存在");
        }
        return Result.success(demand);
    }
    
    @GetMapping("/smart-match")
    public Result<List<Map<String, Object>>> smartMatch(
            @RequestParam(required = false) String city,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkInDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOutDate,
            @RequestParam(required = false) Integer genderRequirement,
            HttpServletRequest request) {
        
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            int creditScore = creditService.getUserCreditScore(userId);
            return Result.error("您的信用分不足（当前：" + creditScore + "分），无法使用智能匹配");
        }
        
        List<Map<String, Object>> matches = demandService.smartMatch(
                userId, city, checkInDate, checkOutDate, genderRequirement);
        
        return Result.success(matches);
    }
}
