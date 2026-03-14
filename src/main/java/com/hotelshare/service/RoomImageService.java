package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.RoomImage;

import java.util.List;

public interface RoomImageService extends IService<RoomImage> {
    List<RoomImage> getRoomImages(Integer roomId);
    boolean addImage(Integer roomId, String imageUrl, String description, Integer sortOrder);
    boolean deleteImage(Integer imageId);
}
