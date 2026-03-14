package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.entity.User;
import com.hotelshare.service.CreditService;
import com.hotelshare.service.CreditService.CreditAction;
import com.hotelshare.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/credit")
public class CreditController {

    @Autowired
    private CreditService creditService;

    @Autowired
    private UserService userService;

    @GetMapping("/score")
    public Result<Map<String, Object>> getMyCreditScore(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        int creditScore = creditService.getUserCreditScore(userId);
        boolean eligible = creditService.isUserEligibleForMatching(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("creditScore", creditScore);
        result.put("eligible", eligible);
        result.put("threshold", CreditService.CREDIT_THRESHOLD);
        result.put("maxScore", CreditService.MAX_CREDIT);
        
        return Result.success(result);
    }

    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getUserCreditScore(@PathVariable Integer userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        int creditScore = creditService.getUserCreditScore(userId);
        boolean eligible = creditService.isUserEligibleForMatching(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("username", user.getUsername());
        result.put("creditScore", creditScore);
        result.put("eligible", eligible);
        
        return Result.success(result);
    }

    @PostMapping("/update")
    public Result<Map<String, Object>> updateCreditScore(
            @RequestParam Integer userId,
            @RequestParam String actionType,
            HttpServletRequest request) {
        
        Integer adminId = (Integer) request.getAttribute("userId");
        User admin = userService.getById(adminId);
        
        if (admin == null || admin.getRole() == null || admin.getRole() != 1) {
            return Result.error("无权限执行此操作");
        }
        
        try {
            CreditAction action = CreditAction.valueOf(actionType);
            boolean success = creditService.updateUserCredit(userId, action);
            
            if (success) {
                int newScore = creditService.getUserCreditScore(userId);
                Map<String, Object> result = new HashMap<>();
                result.put("userId", userId);
                result.put("action", actionType);
                result.put("delta", action.getDelta());
                result.put("description", action.getDescription());
                result.put("newCreditScore", newScore);
                
                return Result.success(result);
            } else {
                return Result.error("更新信用分失败");
            }
        } catch (IllegalArgumentException e) {
            return Result.error("无效的操作类型: " + actionType);
        }
    }

    @PostMapping("/adjust")
    public Result<Map<String, Object>> adjustCreditScore(
            @RequestParam Integer userId,
            @RequestParam int delta,
            HttpServletRequest request) {
        
        Integer adminId = (Integer) request.getAttribute("userId");
        User admin = userService.getById(adminId);
        
        if (admin == null || admin.getRole() == null || admin.getRole() != 1) {
            return Result.error("无权限执行此操作");
        }
        
        boolean success = creditService.updateUserCredit(userId, delta);
        
        if (success) {
            int newScore = creditService.getUserCreditScore(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("delta", delta);
            result.put("newCreditScore", newScore);
            
            return Result.success(result);
        } else {
            return Result.error("更新信用分失败");
        }
    }

    @GetMapping("/actions")
    public Result<Map<String, Object>> getAvailableActions() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Map<String, Object>> actions = new HashMap<>();
        
        for (CreditAction action : CreditAction.values()) {
            Map<String, Object> actionInfo = new HashMap<>();
            actionInfo.put("delta", action.getDelta());
            actionInfo.put("description", action.getDescription());
            actions.put(action.name(), actionInfo);
        }
        
        result.put("actions", actions);
        return Result.success(result);
    }
}
