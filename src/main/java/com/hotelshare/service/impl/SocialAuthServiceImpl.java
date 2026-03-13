package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.SocialAuth;
import com.hotelshare.mapper.SocialAuthMapper;
import com.hotelshare.service.SocialAuthService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SocialAuthServiceImpl extends ServiceImpl<SocialAuthMapper, SocialAuth> implements SocialAuthService {

    @Override
    public List<SocialAuth> getByUserId(Integer userId) {
        LambdaQueryWrapper<SocialAuth> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SocialAuth::getUserId, userId);
        return list(wrapper);
    }

    @Override
    public SocialAuth getByUserIdAndType(Integer userId, Integer authType) {
        LambdaQueryWrapper<SocialAuth> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SocialAuth::getUserId, userId)
               .eq(SocialAuth::getAuthType, authType);
        return getOne(wrapper);
    }
}
