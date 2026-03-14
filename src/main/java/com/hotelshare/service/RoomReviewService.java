package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.RoomReview;

public interface RoomReviewService extends IService<RoomReview> {
    PageResult<RoomReview> getRoomReviews(Integer roomId, Long current, Long size);
    Double getAverageRating(Integer roomId);
    int getReviewCount(Integer roomId);
    boolean addReview(Integer userId, Integer roomId, Integer rating, String content);
}
