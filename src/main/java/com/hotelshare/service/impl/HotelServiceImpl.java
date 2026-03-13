package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Hotel;
import com.hotelshare.mapper.HotelMapper;
import com.hotelshare.service.HotelService;
import org.springframework.stereotype.Service;

@Service
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService {

    @Override
    public Hotel getHotelById(Integer hotelId) {
        return getById(hotelId);
    }

    @Override
    public PageResult<Hotel> getHotelPage(Long current, Long size, String city, Integer starLevel) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        if (starLevel != null) {
            wrapper.eq(Hotel::getStarLevel, starLevel);
        }
        
        wrapper.orderByDesc(Hotel::getCreateTime);
        
        Page<Hotel> page = page(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }
}
