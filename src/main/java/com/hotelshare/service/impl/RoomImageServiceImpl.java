package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.RoomImage;
import com.hotelshare.mapper.RoomImageMapper;
import com.hotelshare.service.RoomImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class RoomImageServiceImpl extends ServiceImpl<RoomImageMapper, RoomImage> implements RoomImageService {

    @Autowired
    private RoomImageMapper roomImageMapper;

    @Override
    public List<RoomImage> getRoomImages(Integer roomId) {
        return roomImageMapper.getByRoomId(roomId);
    }

    @Override
    public boolean addImage(Integer roomId, String imageUrl, String description, Integer sortOrder) {
        RoomImage image = new RoomImage();
        image.setRoomId(roomId);
        image.setImageUrl(imageUrl);
        image.setDescription(description);
        image.setSortOrder(sortOrder != null ? sortOrder : 0);
        image.setCreateTime(new Date());
        return save(image);
    }

    @Override
    public boolean deleteImage(Integer imageId) {
        return removeById(imageId);
    }
}
