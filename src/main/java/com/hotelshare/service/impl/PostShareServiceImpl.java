package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.PostShare;
import com.hotelshare.mapper.PostShareMapper;
import com.hotelshare.service.PostShareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class PostShareServiceImpl extends ServiceImpl<PostShareMapper, PostShare> implements PostShareService {

    @Autowired
    private PostShareMapper postShareMapper;

    @Override
    public boolean recordShare(Integer userId, Integer postId, String shareType) {
        PostShare share = new PostShare();
        share.setUserId(userId);
        share.setPostId(postId);
        share.setShareType(shareType);
        share.setCreateTime(new Date());
        return save(share);
    }

    @Override
    public int getShareCount(Integer postId) {
        return postShareMapper.countByPost(postId);
    }
}
