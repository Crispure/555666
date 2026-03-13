package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.RoomSearchDTO;
import com.hotelshare.entity.Room;
import com.hotelshare.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @PostMapping("/search")
    public Result<PageResult<Room>> searchRooms(@RequestBody RoomSearchDTO searchDTO) {
        PageResult<Room> result = roomService.searchRooms(searchDTO);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Room> getRoomById(@PathVariable Integer id) {
        Room room = roomService.getById(id);
        if (room == null) {
            return Result.error("房间不存在");
        }
        return Result.success(room);
    }
}
