package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.dto.MatchRequestDTO;
import com.hotelshare.dto.MatchResultDTO;
import com.hotelshare.dto.MatchStatusDTO;
import com.hotelshare.entity.ShareMatch;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.entity.User;
import com.hotelshare.service.CreditService;
import com.hotelshare.service.MatchService;
import com.hotelshare.service.ShareMatchService;
import com.hotelshare.service.ShareRequestService;
import com.hotelshare.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    @Autowired
    private ShareRequestService shareRequestService;

    @Autowired
    private ShareMatchService shareMatchService;

    @Autowired
    private MatchService matchService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private CreditService creditService;

    @PostMapping("/request")
    public Result<Void> createMatchRequest(@Valid @RequestBody MatchRequestDTO requestDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            int creditScore = creditService.getUserCreditScore(userId);
            return Result.error("您的信用分不足（当前：" + creditScore + "分），无法发起拼房请求。信用分需达到" + CreditService.CREDIT_THRESHOLD + "分才能参与拼房。");
        }

        ShareRequest shareRequest = new ShareRequest();
        shareRequest.setUserId(userId);
        shareRequest.setRoomId(requestDTO.getRoomId());
        shareRequest.setCheckInDate(Date.valueOf(requestDTO.getCheckInDate()));
        shareRequest.setCheckOutDate(Date.valueOf(requestDTO.getCheckOutDate()));
        shareRequest.setGenderRequirement(requestDTO.getGenderRequirement());
        shareRequest.setStatus(0);

        boolean saved = shareRequestService.save(shareRequest);
        return saved ? Result.success() : Result.error("创建拼房请求失败");
    }

    @GetMapping("/recommendations")
    public Result<Map<String, Object>> getRecommendations(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) String checkInDate,
            @RequestParam(required = false) String checkOutDate,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            int creditScore = creditService.getUserCreditScore(userId);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("creditBlocked", true);
            errorResult.put("creditScore", creditScore);
            errorResult.put("threshold", CreditService.CREDIT_THRESHOLD);
            errorResult.put("message", "您的信用分不足（当前：" + creditScore + "分），无法查看匹配推荐。信用分需达到" + CreditService.CREDIT_THRESHOLD + "分才能参与拼房。");
            return Result.success(errorResult);
        }

        if (roomId != null && checkInDate != null && checkOutDate != null) {
            List<Map<String, Object>> recommendations = matchService.findMatches(userId, roomId, checkInDate, checkOutDate);
            Map<String, Object> result = new HashMap<>();
            result.put("records", recommendations);
            result.put("total", recommendations.size());
            return Result.success(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("records", new ArrayList<>());
            result.put("total", 0);
            result.put("message", "请选择房间和日期进行匹配");
            return Result.success(result);
        }
    }

    @GetMapping("/recommendations-with-tags")
    public Result<Map<String, Object>> getRecommendationsWithTags(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) String checkInDate,
            @RequestParam(required = false) String checkOutDate,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            int creditScore = creditService.getUserCreditScore(userId);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("creditBlocked", true);
            errorResult.put("creditScore", creditScore);
            errorResult.put("threshold", CreditService.CREDIT_THRESHOLD);
            errorResult.put("message", "您的信用分不足（当前：" + creditScore + "分），无法查看匹配推荐。信用分需达到" + CreditService.CREDIT_THRESHOLD + "分才能参与拼房。");
            return Result.success(errorResult);
        }

        if (roomId != null && checkInDate != null && checkOutDate != null) {
            List<MatchResultDTO> recommendations = matchService.findMatchesWithTags(userId, roomId, checkInDate, checkOutDate, tags);
            Map<String, Object> result = new HashMap<>();
            result.put("records", recommendations);
            result.put("total", recommendations.size());
            return Result.success(result);
        } else {
            Map<String, Object> result = new HashMap<>();
            result.put("records", new ArrayList<>());
            result.put("total", 0);
            result.put("message", "请选择房间和日期进行匹配");
            return Result.success(result);
        }
    }

    @GetMapping("/received")
    public Result<List<ShareMatch>> getReceivedRequests(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<ShareMatch> matches = shareMatchService.getReceivedRequests(userId);
        return Result.success(matches);
    }

    @PutMapping("/{matchId}/status")
    public Result<Void> updateMatchStatus(@PathVariable Integer matchId, @Valid @RequestBody MatchStatusDTO statusDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        ShareMatch match = shareMatchService.getById(matchId);
        if (match == null) {
            return Result.error("匹配记录不存在");
        }

        ShareRequest requestRecord = shareRequestService.getById(match.getRequestId());
        if (requestRecord == null || !requestRecord.getUserId().equals(userId)) {
            return Result.error("无权操作此匹配请求");
        }

        match.setStatus(statusDTO.getStatus());
        boolean updated = shareMatchService.updateById(match);

        return updated ? Result.success() : Result.error("更新失败");
    }

    @GetMapping("/{matchId}/partner")
    public Result<Map<String, Object>> getPartnerInfo(@PathVariable Integer matchId, HttpServletRequest request) {
        ShareMatch match = shareMatchService.getById(matchId);
        if (match == null) {
            return Result.error("匹配记录不存在");
        }

        Integer partnerId = match.getUserId();
        User partner = userService.getById(partnerId);
        if (partner == null) {
            return Result.error("用户信息不存在");
        }

        partner.setPassword(null);

        Map<String, Object> result = new HashMap<>();
        result.put("partner", partner);
        result.put("match", match);

        return Result.success(result);
    }

    @GetMapping("/poster")
    public Result<Map<String, Object>> getPosterData(@RequestParam Integer requestId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        ShareRequest shareRequest = shareRequestService.getById(requestId);
        if (shareRequest == null || !shareRequest.getUserId().equals(userId)) {
            return Result.error("无权访问此请求");
        }

        Map<String, Object> posterData = matchService.generatePosterData(shareRequest);
        return Result.success(posterData);
    }
}
