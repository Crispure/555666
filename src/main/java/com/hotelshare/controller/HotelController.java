package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.ReviewCreateDTO;
import com.hotelshare.entity.Hotel;
import com.hotelshare.entity.HotelImage;
import com.hotelshare.entity.HotelReview;
import com.hotelshare.entity.Room;
import com.hotelshare.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private RoomService roomService;
    
    @Autowired
    private HotelReviewService hotelReviewService;
    
    @Autowired
    private HotelImageService hotelImageService;

    @GetMapping("/list")
    public Result<PageResult<Hotel>> getHotelList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer starLevel) {
        
        PageResult<Hotel> result = hotelService.getHotelPage(current, size, city, starLevel);
        return Result.success(result);
    }
    
    @GetMapping("/search")
    public Result<PageResult<Hotel>> searchHotels(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer starLevel,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkInDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkOutDate) {
        
        PageResult<Hotel> result = hotelService.searchHotels(
                current, size, keyword, city, starLevel, 
                minPrice, maxPrice, checkInDate, checkOutDate);
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getHotelById(@PathVariable Integer id) {
        Hotel hotel = hotelService.getById(id);
        if (hotel == null) {
            return Result.error("酒店不存在");
        }
        
        PageResult<Room> roomsResult = roomService.getRoomPage(1L, 100L, id);
        List<HotelImage> images = hotelImageService.getHotelImages(id);
        Double avgRating = hotelReviewService.getAverageRating(id);
        int reviewCount = hotelReviewService.getReviewCount(id);
        
        BigDecimal minPrice = roomsResult.getRecords().stream()
            .map(Room::getPrice)
            .min(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
        
        hotel.setMinPrice(minPrice);
        hotel.setAvgRating(avgRating != null ? avgRating : 0.0);
        hotel.setReviewCount(reviewCount);
        hotel.setRooms(roomsResult.getRecords());
        
        Map<String, Object> result = new HashMap<>();
        result.put("hotel", hotel);
        result.put("rooms", roomsResult.getRecords());
        result.put("images", images);
        result.put("avgRating", avgRating != null ? avgRating : 0.0);
        result.put("reviewCount", reviewCount);
        result.put("minPrice", minPrice);
        
        return Result.success(result);
    }
    
    @GetMapping("/{hotelId}/reviews")
    public Result<PageResult<HotelReview>> getHotelReviews(
            @PathVariable Integer hotelId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        PageResult<HotelReview> result = hotelReviewService.getHotelReviews(hotelId, current, size);
        return Result.success(result);
    }
    
    @PostMapping("/{hotelId}/reviews")
    public Result<Void> addHotelReview(
            @PathVariable Integer hotelId,
            @RequestBody @Valid ReviewCreateDTO dto,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        Hotel hotel = hotelService.getById(hotelId);
        if (hotel == null) {
            return Result.error("酒店不存在");
        }
        
        boolean success = hotelReviewService.addReview(userId, hotelId, dto.getRating(), dto.getContent());
        return success ? Result.success() : Result.error("添加评论失败");
    }
    
    @GetMapping("/{hotelId}/images")
    public Result<List<HotelImage>> getHotelImages(@PathVariable Integer hotelId) {
        List<HotelImage> images = hotelImageService.getHotelImages(hotelId);
        return Result.success(images);
    }
    
    @PostMapping("/{hotelId}/images")
    public Result<Void> addHotelImage(
            @PathVariable Integer hotelId,
            @RequestParam String imageUrl,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer sortOrder) {
        
        Hotel hotel = hotelService.getById(hotelId);
        if (hotel == null) {
            return Result.error("酒店不存在");
        }
        
        boolean success = hotelImageService.addImage(hotelId, imageUrl, description, sortOrder);
        return success ? Result.success() : Result.error("添加图片失败");
    }
    
    @DeleteMapping("/images/{imageId}")
    public Result<Void> deleteHotelImage(@PathVariable Integer imageId) {
        boolean success = hotelImageService.deleteImage(imageId);
        return success ? Result.success() : Result.error("删除图片失败");
    }
}
