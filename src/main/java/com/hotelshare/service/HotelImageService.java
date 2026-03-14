package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.HotelImage;

import java.util.List;

public interface HotelImageService extends IService<HotelImage> {
    List<HotelImage> getHotelImages(Integer hotelId);
    boolean addImage(Integer hotelId, String imageUrl, String description, Integer sortOrder);
    boolean deleteImage(Integer imageId);
}
