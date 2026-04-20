package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.dto.RoomSearchDTO;
import com.hotelshare.entity.Room;
import com.hotelshare.mapper.RoomMapper;
import com.hotelshare.service.RoomService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    @Override
    public Room getRoomById(Integer roomId) {
        return getById(roomId);
    }

    @Override
    public PageResult<Room> searchRooms(RoomSearchDTO searchDTO) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();

        if (searchDTO.getRoomType() != null && !searchDTO.getRoomType().isEmpty()) {
            wrapper.eq(Room::getRoomType, searchDTO.getRoomType());
        }
        if (searchDTO.getMinPrice() != null) {
            wrapper.ge(Room::getPrice, searchDTO.getMinPrice());
        }
        if (searchDTO.getMaxPrice() != null) {
            wrapper.le(Room::getPrice, searchDTO.getMaxPrice());
        }
        if (searchDTO.getFacilities() != null && !searchDTO.getFacilities().isEmpty()) {
            wrapper.like(Room::getDescription, searchDTO.getFacilities());
        }

        // 只查询可拼房的房间
        wrapper.eq(Room::getStatus, 0);
        wrapper.orderByAsc(Room::getPrice);

        Page<Room> page = page(new Page<>(searchDTO.getCurrent(), searchDTO.getSize()), wrapper);
        return new PageResult<>(page.getTotal(), searchDTO.getCurrent(), searchDTO.getSize(), page.getRecords());
    }

    @Override
    public PageResult<Room> getRoomPage(Long current, Long size, Integer hotelId) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();

        if (hotelId != null) {
            wrapper.eq(Room::getHotelId, hotelId);
        }

        wrapper.orderByDesc(Room::getCreateTime);

        Page<Room> page = page(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }

    @Override
    public Map<String, Object> getOccupancyStats() {
        long totalRooms = count();
        long availableRooms = count(new LambdaQueryWrapper<Room>().eq(Room::getStatus, 0));
        long fullRooms = count(new LambdaQueryWrapper<Room>().eq(Room::getStatus, 1));
        long maintenanceRooms = count(new LambdaQueryWrapper<Room>().eq(Room::getStatus, 2));

        double occupancyRate = totalRooms > 0 ? (double) fullRooms / totalRooms * 100 : 0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRooms", totalRooms);
        stats.put("availableRooms", availableRooms);
        stats.put("fullRooms", fullRooms);
        stats.put("maintenanceRooms", maintenanceRooms);
        stats.put("occupancyRate", Math.round(occupancyRate * 100) / 100.0);

        return stats;
    }

    @Override
    public List<Room> getRoomsByHotelId(Integer hotelId) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getHotelId, hotelId);
        return list(wrapper);
    }
}
