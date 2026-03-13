package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.ShareMatch;
import com.hotelshare.mapper.ShareMatchMapper;
import com.hotelshare.service.ShareMatchService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShareMatchServiceImpl extends ServiceImpl<ShareMatchMapper, ShareMatch> implements ShareMatchService {

    @Override
    public List<ShareMatch> getReceivedRequests(Integer userId) {
        LambdaQueryWrapper<ShareMatch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareMatch::getUserId, userId)
                .orderByDesc(ShareMatch::getCreateTime);
        return list(wrapper);
    }
}
