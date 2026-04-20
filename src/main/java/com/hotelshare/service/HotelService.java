package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Hotel;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public interface HotelService extends IService<Hotel> {
    Hotel getHotelById(Integer hotelId);
    PageResult<Hotel> getHotelPage(Long current, Long size, String city, Integer starLevel);
    
    PageResult<Hotel> searchHotels(Long current, Long size, String keyword, 
            String city, Integer starLevel, BigDecimal minPrice, BigDecimal maxPrice,
            Date checkInDate, Date checkOutDate);
    
    List<Hotel> getHotelsByCity(String city);
}
