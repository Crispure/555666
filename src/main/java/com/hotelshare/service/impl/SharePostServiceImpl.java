package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.SharePost;
import com.hotelshare.mapper.SharePostMapper;
import com.hotelshare.service.SharePostService;
import org.springframework.stereotype.Service;

@Service
public class SharePostServiceImpl extends ServiceImpl<SharePostMapper, SharePost> implements SharePostService {

    @Override
    public PageResult<SharePost> getPostPage(Long current, Long size, Integer hotelId, String keyword) {
        LambdaQueryWrapper<SharePost> wrapper = new LambdaQueryWrapper<>();

        // 只查询正常状态的帖子
        wrapper.eq(SharePost::getStatus, 0);

        if (hotelId != null) {
            wrapper.eq(SharePost::getHotelId, hotelId);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(SharePost::getTitle, keyword)
                              .or()
                              .like(SharePost::getContent, keyword));
        }

        wrapper.orderByDesc(SharePost::getCreateTime);

        Page<SharePost> page = page(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }
}
