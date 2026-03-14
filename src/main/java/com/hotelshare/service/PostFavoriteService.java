package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.PostFavorite;
import com.hotelshare.entity.SharePost;

public interface PostFavoriteService extends IService<PostFavorite> {
    boolean addFavorite(Integer userId, Integer postId);
    boolean removeFavorite(Integer userId, Integer postId);
    boolean isFavorited(Integer userId, Integer postId);
    PageResult<SharePost> getUserFavorites(Integer userId, Long current, Long size);
    boolean toggleFavorite(Integer userId, Integer postId);
}
