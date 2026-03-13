package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.InterestTag;

public interface InterestTagService extends IService<InterestTag> {
    InterestTag getInterestTagById(Integer tagId);
}
