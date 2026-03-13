package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Hotel;

public interface HotelService extends IService<Hotel> {
    Hotel getHotelById(Integer hotelId);
    PageResult<Hotel> getHotelPage(Long current, Long size, String city, Integer starLevel);
}
