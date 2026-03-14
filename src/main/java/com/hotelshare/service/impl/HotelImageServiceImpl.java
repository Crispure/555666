package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.HotelImage;
import com.hotelshare.mapper.HotelImageMapper;
import com.hotelshare.service.HotelImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class HotelImageServiceImpl extends ServiceImpl<HotelImageMapper, HotelImage> implements HotelImageService {

    @Autowired
    private HotelImageMapper hotelImageMapper;

    @Override
    public List<HotelImage> getHotelImages(Integer hotelId) {
        return hotelImageMapper.getByHotelId(hotelId);
    }

    @Override
    public boolean addImage(Integer hotelId, String imageUrl, String description, Integer sortOrder) {
        HotelImage image = new HotelImage();
        image.setHotelId(hotelId);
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
