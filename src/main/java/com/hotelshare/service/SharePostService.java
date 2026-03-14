package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.SharePost;

import java.util.List;

public interface SharePostService extends IService<SharePost> {
    
    SharePost createPost(Integer demandId, Integer userId, String title, String content, String images);
    
    SharePost getPostDetail(Integer postId);
    
    List<SharePost> getPostList();
    
    List<SharePost> getUserPosts(Integer userId);
    
    PageResult<SharePost> getPostPage(Long current, Long size, Integer hotelId);
    
    boolean incrementViewCount(Integer postId);
    
    boolean toggleLike(Integer postId, Integer userId);
    
    boolean deletePost(Integer postId, Integer userId);
    
    boolean topPost(Integer postId, Integer userId, boolean isTop);
}
