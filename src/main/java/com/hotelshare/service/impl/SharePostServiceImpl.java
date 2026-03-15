package com.hotelshare.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.SharePost;
import com.hotelshare.mapper.SharePostMapper;
import com.hotelshare.service.SharePostService;

@Service
public class SharePostServiceImpl extends ServiceImpl<SharePostMapper, SharePost> implements SharePostService {
    
    @Autowired
    private SharePostMapper postMapper;

    @Override
    @Transactional
    public SharePost createPost(Integer demandId, Integer userId, String title, String content, String images) {
        SharePost post = new SharePost();
        post.setDemandId(demandId);
        post.setUserId(userId);
        post.setTitle(title);
        post.setContent(content);
        post.setImages(images);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setIsTop(0);
        post.setStatus(SharePost.STATUS_NORMAL);
        
        save(post);
        
        return post;
    }

    @Override
    public SharePost getPostDetail(Integer postId) {
        SharePost post = postMapper.selectDetailById(postId);
        if (post != null) {
            postMapper.incrementViewCount(postId);
        }
        return post;
    }

    @Override
    public List<SharePost> getPostList() {
        return postMapper.selectPostsWithDetail();
    }

    @Override
    public List<SharePost> getUserPosts(Integer userId) {
        return postMapper.selectByUserId(userId);
    }

    @Override
    public PageResult<SharePost> getPostPage(Long current, Long size, Integer hotelId) {
        Page<SharePost> page = new Page<>(current, size);
        page.setSearchCount(false);
        IPage<SharePost> result = postMapper.selectPostsWithDetailPage(page, hotelId);
        Long total = postMapper.selectCount(
            new LambdaQueryWrapper<SharePost>().eq(SharePost::getStatus, 1)
                .eq(hotelId != null, SharePost::getHotelId, hotelId)
        );
        return new PageResult<>(total, current, size, result.getRecords());
    }

    @Override
    public boolean incrementViewCount(Integer postId) {
        return postMapper.incrementViewCount(postId) > 0;
    }

    @Override
    @Transactional
    public boolean toggleLike(Integer postId, Integer userId) {
        return true;
    }

    @Override
    @Transactional
    public boolean deletePost(Integer postId, Integer userId) {
        SharePost post = getById(postId);
        if (post == null || !post.getUserId().equals(userId)) {
            return false;
        }
        post.setStatus(SharePost.STATUS_DELETED);
        return updateById(post);
    }

    @Override
    @Transactional
    public boolean topPost(Integer postId, Integer userId, boolean isTop) {
        SharePost post = getById(postId);
        if (post == null || !post.getUserId().equals(userId)) {
            return false;
        }
        post.setIsTop(isTop ? 1 : 0);
        return updateById(post);
    }
}
