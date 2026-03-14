package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.PostShare;

public interface PostShareService extends IService<PostShare> {
    boolean recordShare(Integer userId, Integer postId, String shareType);
    int getShareCount(Integer postId);
}
