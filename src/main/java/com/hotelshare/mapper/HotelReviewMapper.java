package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.HotelReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface HotelReviewMapper extends BaseMapper<HotelReview> {
    
    @Select("SELECT AVG(CAST(rating AS FLOAT)) FROM HotelReview WHERE hotel_id = #{hotelId} AND status = 1")
    Double getAverageRating(@Param("hotelId") Integer hotelId);
    
    @Select("SELECT COUNT(*) FROM HotelReview WHERE hotel_id = #{hotelId} AND status = 1")
    int countByHotel(@Param("hotelId") Integer hotelId);
    
    List<Map<String, Object>> getReviewStats(@Param("hotelId") Integer hotelId);
}
