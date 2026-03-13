package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.SharePost;

public interface SharePostService extends IService<SharePost> {
    PageResult<SharePost> getPostPage(Long current, Long size, Integer hotelId, String keyword);
}
