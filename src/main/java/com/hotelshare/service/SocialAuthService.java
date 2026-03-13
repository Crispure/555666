package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.SocialAuth;

import java.util.List;

public interface SocialAuthService extends IService<SocialAuth> {
    List<SocialAuth> getByUserId(Integer userId);
    SocialAuth getByUserIdAndType(Integer userId, Integer authType);
}
