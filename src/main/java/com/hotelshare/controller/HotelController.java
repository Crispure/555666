package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.entity.Hotel;
import com.hotelshare.entity.Room;
import com.hotelshare.service.HotelService;
import com.hotelshare.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private RoomService roomService;

    @GetMapping("/list")
    public Result<PageResult<Hotel>> getHotelList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer starLevel) {
        
        PageResult<Hotel> result = hotelService.getHotelPage(current, size, city, starLevel);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getHotelById(@PathVariable Integer id) {
        Hotel hotel = hotelService.getById(id);
        if (hotel == null) {
            return Result.error("酒店不存在");
        }
        
        PageResult<Room> roomsResult = roomService.getRoomPage(1L, 100L, id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("hotel", hotel);
        result.put("rooms", roomsResult.getRecords());
        
        return Result.success(result);
    }
}
