package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Hotel;
import com.hotelshare.entity.Room;
import com.hotelshare.entity.ShareDemand;
import com.hotelshare.mapper.HotelMapper;
import com.hotelshare.mapper.RoomMapper;
import com.hotelshare.mapper.ShareDemandMapper;
import com.hotelshare.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService {

    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private ShareDemandMapper shareDemandMapper;

    @Override
    public Hotel getHotelById(Integer hotelId) {
        return getById(hotelId);
    }

    @Override
    public PageResult<Hotel> getHotelPage(Long current, Long size, String city, Integer starLevel) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        if (starLevel != null) {
            wrapper.eq(Hotel::getStarLevel, starLevel);
        }
        
        wrapper.orderByDesc(Hotel::getCreateTime);
        
        Page<Hotel> page = page(new Page<>(current, size), wrapper);
        
        for (Hotel hotel : page.getRecords()) {
            BigDecimal minPrice = getMinPriceByHotelId(hotel.getHotelId());
            hotel.setMinPrice(minPrice);
        }
        
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }
    
    @Override
    public PageResult<Hotel> searchHotels(Long current, Long size, String keyword, 
            String city, Integer starLevel, BigDecimal minPrice, BigDecimal maxPrice,
            Date checkInDate, Date checkOutDate) {
        
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(Hotel::getHotelName, keyword)
                .or()
                .like(Hotel::getAddress, keyword)
                .or()
                .like(Hotel::getDescription, keyword)
            );
        }
        
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        
        if (starLevel != null) {
            wrapper.eq(Hotel::getStarLevel, starLevel);
        }
        
        wrapper.orderByDesc(Hotel::getCreateTime);
        
        Page<Hotel> page = page(new Page<>(current, size), wrapper);
        
        List<Hotel> filteredHotels = new ArrayList<>();
        
        for (Hotel hotel : page.getRecords()) {
            BigDecimal hotelMinPrice = getMinPriceByHotelId(hotel.getHotelId());
            hotel.setMinPrice(hotelMinPrice);
            
            if (minPrice != null && hotelMinPrice.compareTo(minPrice) < 0) {
                continue;
            }
            if (maxPrice != null && hotelMinPrice.compareTo(maxPrice) > 0) {
                continue;
            }
            
            if (checkInDate != null && checkOutDate != null) {
                if (!hasAvailableRoom(hotel.getHotelId(), checkInDate, checkOutDate)) {
                    continue;
                }
            }
            
            filteredHotels.add(hotel);
        }
        
        return new PageResult<>((long) filteredHotels.size(), current, size, filteredHotels);
    }
    
    private boolean hasAvailableRoom(Integer hotelId, Date checkInDate, Date checkOutDate) {
        LambdaQueryWrapper<Room> roomWrapper = new LambdaQueryWrapper<>();
        roomWrapper.eq(Room::getHotelId, hotelId);
        List<Room> rooms = roomMapper.selectList(roomWrapper);
        
        if (rooms.isEmpty()) {
            return false;
        }
        
        for (Room room : rooms) {
            LambdaQueryWrapper<ShareDemand> demandWrapper = new LambdaQueryWrapper<>();
            demandWrapper.eq(ShareDemand::getRoomId, room.getRoomId())
                        .eq(ShareDemand::getStatus, ShareDemand.STATUS_SEARCHING)
                        .le(ShareDemand::getCheckInDate, checkOutDate)
                        .ge(ShareDemand::getCheckOutDate, checkInDate);
            
            long conflictingDemands = shareDemandMapper.selectCount(demandWrapper);
            
            if (conflictingDemands == 0) {
                return true;
            }
        }
        
        return true;
    }
    
    private BigDecimal getMinPriceByHotelId(Integer hotelId) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getHotelId, hotelId)
               .orderByAsc(Room::getPrice);
        
        Page<Room> page = roomMapper.selectPage(new Page<>(1, 1), wrapper);
        if (page.getRecords().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return page.getRecords().get(0).getPrice();
    }

    @Override
    public List<Hotel> getHotelsByCity(String city) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getCity, city);
        return list(wrapper);
    }
}
