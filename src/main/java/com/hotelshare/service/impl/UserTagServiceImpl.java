package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.UserTag;
import com.hotelshare.mapper.UserTagMapper;
import com.hotelshare.service.UserTagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserTagServiceImpl extends ServiceImpl<UserTagMapper, UserTag> implements UserTagService {

    @Override
    public List<UserTag> getTagsByUserId(Integer userId) {
        LambdaQueryWrapper<UserTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserTag::getUserId, userId);
        return list(wrapper);
    }

    @Override
    public boolean removeByUserId(Integer userId) {
        LambdaQueryWrapper<UserTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserTag::getUserId, userId);
        return remove(wrapper);
    }
}
