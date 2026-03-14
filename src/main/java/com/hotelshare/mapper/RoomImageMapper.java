package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.RoomImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoomImageMapper extends BaseMapper<RoomImage> {
    
    @Select("SELECT * FROM RoomImage WHERE room_id = #{roomId} ORDER BY sort_order ASC")
    List<RoomImage> getByRoomId(@Param("roomId") Integer roomId);
}
