package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.HotelReview;
import com.hotelshare.mapper.HotelReviewMapper;
import com.hotelshare.service.HotelReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class HotelReviewServiceImpl extends ServiceImpl<HotelReviewMapper, HotelReview> implements HotelReviewService {

    @Autowired
    private HotelReviewMapper hotelReviewMapper;

    @Override
    public PageResult<HotelReview> getHotelReviews(Integer hotelId, Long current, Long size) {
        Page<HotelReview> page = new Page<>(current, size);
        LambdaQueryWrapper<HotelReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HotelReview::getHotelId, hotelId)
               .eq(HotelReview::getStatus, 1)
               .orderByDesc(HotelReview::getCreateTime);
        
        Page<HotelReview> reviewPage = page(page, wrapper);
        return new PageResult<>(reviewPage.getRecords(), reviewPage.getTotal(), current, size);
    }

    @Override
    public Double getAverageRating(Integer hotelId) {
        return hotelReviewMapper.getAverageRating(hotelId);
    }

    @Override
    public int getReviewCount(Integer hotelId) {
        return hotelReviewMapper.countByHotel(hotelId);
    }

    @Override
    public boolean addReview(Integer userId, Integer hotelId, Integer rating, String content) {
        HotelReview review = new HotelReview();
        review.setUserId(userId);
        review.setHotelId(hotelId);
        review.setRating(rating);
        review.setContent(content);
        review.setStatus(1);
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());
        return save(review);
    }
}
