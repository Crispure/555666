package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.HotelReview;

public interface HotelReviewService extends IService<HotelReview> {
    PageResult<HotelReview> getHotelReviews(Integer hotelId, Long current, Long size);
    Double getAverageRating(Integer hotelId);
    int getReviewCount(Integer hotelId);
    boolean addReview(Integer userId, Integer hotelId, Integer rating, String content);
}
