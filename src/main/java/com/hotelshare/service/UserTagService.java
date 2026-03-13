package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.UserTag;

import java.util.List;

public interface UserTagService extends IService<UserTag> {
    List<UserTag> getTagsByUserId(Integer userId);
    boolean removeByUserId(Integer userId);
}
