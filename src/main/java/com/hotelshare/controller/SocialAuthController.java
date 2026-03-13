package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.dto.SocialAuthDTO;
import com.hotelshare.entity.SocialAuth;
import com.hotelshare.service.SocialAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class SocialAuthController {

    @Autowired
    private SocialAuthService socialAuthService;

    @PostMapping("/auth")
    public Result<Void> submitAuth(@Valid @RequestBody SocialAuthDTO authDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        // 检查是否已存在该类型的认证
        SocialAuth existAuth = socialAuthService.getByUserIdAndType(userId, authDTO.getAuthType());

        if (existAuth != null) {
            // 更新认证信息
            existAuth.setAuthStatus(1);
            existAuth.setAuthInfo(authDTO.getAuthInfo());
            socialAuthService.updateById(existAuth);
        } else {
            // 创建新认证
            SocialAuth socialAuth = new SocialAuth();
            socialAuth.setUserId(userId);
            socialAuth.setAuthType(authDTO.getAuthType());
            socialAuth.setAuthStatus(1);
            socialAuth.setAuthInfo(authDTO.getAuthInfo());
            socialAuthService.save(socialAuth);
        }

        return Result.success();
    }

    @GetMapping("/auth")
    public Result<List<SocialAuth>> getUserAuths(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<SocialAuth> auths = socialAuthService.getByUserId(userId);
        return Result.success(auths);
    }
}
