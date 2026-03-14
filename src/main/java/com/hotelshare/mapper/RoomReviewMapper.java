package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.RoomReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoomReviewMapper extends BaseMapper<RoomReview> {
    
    @Select("SELECT AVG(CAST(rating AS FLOAT)) FROM RoomReview WHERE room_id = #{roomId} AND status = 1")
    Double getAverageRating(@Param("roomId") Integer roomId);
    
    @Select("SELECT COUNT(*) FROM RoomReview WHERE room_id = #{roomId} AND status = 1")
    int countByRoom(@Param("roomId") Integer roomId);
}
