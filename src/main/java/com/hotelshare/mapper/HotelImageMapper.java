package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.HotelImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HotelImageMapper extends BaseMapper<HotelImage> {
    
    @Select("SELECT * FROM HotelImage WHERE hotel_id = #{hotelId} ORDER BY sort_order ASC")
    List<HotelImage> getByHotelId(@Param("hotelId") Integer hotelId);
}
