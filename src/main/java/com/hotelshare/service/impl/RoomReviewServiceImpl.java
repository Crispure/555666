package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.RoomReview;
import com.hotelshare.mapper.RoomReviewMapper;
import com.hotelshare.service.RoomReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class RoomReviewServiceImpl extends ServiceImpl<RoomReviewMapper, RoomReview> implements RoomReviewService {

    @Autowired
    private RoomReviewMapper roomReviewMapper;

    @Override
    public PageResult<RoomReview> getRoomReviews(Integer roomId, Long current, Long size) {
        Page<RoomReview> page = new Page<>(current, size);
        LambdaQueryWrapper<RoomReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomReview::getRoomId, roomId)
               .eq(RoomReview::getStatus, 1)
               .orderByDesc(RoomReview::getCreateTime);
        
        Page<RoomReview> reviewPage = page(page, wrapper);
        return new PageResult<>(reviewPage.getRecords(), reviewPage.getTotal(), current, size);
    }

    @Override
    public Double getAverageRating(Integer roomId) {
        return roomReviewMapper.getAverageRating(roomId);
    }

    @Override
    public int getReviewCount(Integer roomId) {
        return roomReviewMapper.countByRoom(roomId);
    }

    @Override
    public boolean addReview(Integer userId, Integer roomId, Integer rating, String content) {
        RoomReview review = new RoomReview();
        review.setUserId(userId);
        review.setRoomId(roomId);
        review.setRating(rating);
        review.setContent(content);
        review.setStatus(1);
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());
        return save(review);
    }
}
