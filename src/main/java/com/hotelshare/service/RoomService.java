package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.dto.RoomSearchDTO;
import com.hotelshare.entity.Room;

import java.util.List;
import java.util.Map;

public interface RoomService extends IService<Room> {
    Room getRoomById(Integer roomId);
    PageResult<Room> searchRooms(RoomSearchDTO searchDTO);
    PageResult<Room> getRoomPage(Long current, Long size, Integer hotelId);
    Map<String, Object> getOccupancyStats();
    List<Room> getRoomsByHotelId(Integer hotelId);
}
