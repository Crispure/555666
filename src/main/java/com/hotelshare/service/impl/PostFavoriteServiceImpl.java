package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.PostFavorite;
import com.hotelshare.entity.SharePost;
import com.hotelshare.mapper.PostFavoriteMapper;
import com.hotelshare.mapper.SharePostMapper;
import com.hotelshare.service.PostFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostFavoriteServiceImpl extends ServiceImpl<PostFavoriteMapper, PostFavorite> implements PostFavoriteService {

    @Autowired
    private PostFavoriteMapper postFavoriteMapper;
    
    @Autowired
    private SharePostMapper sharePostMapper;

    @Override
    @Transactional
    public boolean addFavorite(Integer userId, Integer postId) {
        if (isFavorited(userId, postId)) {
            return true;
        }
        
        PostFavorite favorite = new PostFavorite();
        favorite.setUserId(userId);
        favorite.setPostId(postId);
        favorite.setCreateTime(new Date());
        
        boolean saved = save(favorite);
        
        if (saved) {
            SharePost post = sharePostMapper.selectById(postId);
            if (post != null) {
                post.setLikeCount(post.getLikeCount() == null ? 1 : post.getLikeCount() + 1);
                sharePostMapper.updateById(post);
            }
        }
        
        return saved;
    }

    @Override
    @Transactional
    public boolean removeFavorite(Integer userId, Integer postId) {
        LambdaQueryWrapper<PostFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostFavorite::getUserId, userId)
               .eq(PostFavorite::getPostId, postId);
        
        boolean removed = remove(wrapper);
        
        if (removed) {
            SharePost post = sharePostMapper.selectById(postId);
            if (post != null && post.getLikeCount() != null && post.getLikeCount() > 0) {
                post.setLikeCount(post.getLikeCount() - 1);
                sharePostMapper.updateById(post);
            }
        }
        
        return removed;
    }

    @Override
    public boolean isFavorited(Integer userId, Integer postId) {
        return postFavoriteMapper.countByUserAndPost(userId, postId) > 0;
    }

    @Override
    public PageResult<SharePost> getUserFavorites(Integer userId, Long current, Long size) {
        Page<PostFavorite> page = new Page<>(current, size);
        LambdaQueryWrapper<PostFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostFavorite::getUserId, userId)
               .orderByDesc(PostFavorite::getCreateTime);
        
        Page<PostFavorite> favoritePage = page(page, wrapper);
        
        List<SharePost> posts = favoritePage.getRecords().stream()
                .map(favorite -> sharePostMapper.selectById(favorite.getPostId()))
                .filter(post -> post != null)
                .collect(Collectors.toList());
        
        return new PageResult<>(posts, favoritePage.getTotal(), current, size);
    }

    @Override
    @Transactional
    public boolean toggleFavorite(Integer userId, Integer postId) {
        if (isFavorited(userId, postId)) {
            return removeFavorite(userId, postId);
        } else {
            return addFavorite(userId, postId);
        }
    }
}
