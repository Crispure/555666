package com.hotelshare.service.impl;

import com.hotelshare.entity.InterestTag;
import com.hotelshare.mapper.InterestTagMapper;
import com.hotelshare.service.InterestTagService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class InterestTagServiceImpl extends ServiceImpl<InterestTagMapper, InterestTag> implements InterestTagService {
    @Override
    public InterestTag getInterestTagById(Integer tagId) {
        return baseMapper.selectById(tagId);
    }
}