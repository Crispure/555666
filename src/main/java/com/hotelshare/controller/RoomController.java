package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.ReviewCreateDTO;
import com.hotelshare.dto.RoomSearchDTO;
import com.hotelshare.entity.Room;
import com.hotelshare.entity.RoomImage;
import com.hotelshare.entity.RoomReview;
import com.hotelshare.service.RoomImageService;
import com.hotelshare.service.RoomReviewService;
import com.hotelshare.service.RoomService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private RoomService roomService;
    
    @Autowired
    private RoomReviewService roomReviewService;
    
    @Autowired
    private RoomImageService roomImageService;

    @PostMapping("/search")
    public Result<PageResult<Room>> searchRooms(@RequestBody RoomSearchDTO searchDTO) {
        PageResult<Room> result = roomService.searchRooms(searchDTO);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getRoomById(@PathVariable Integer id) {
        Room room = roomService.getById(id);
        if (room == null) {
            return Result.error("房间不存在");
        }
        
        List<RoomImage> images = roomImageService.getRoomImages(id);
        Double avgRating = roomReviewService.getAverageRating(id);
        int reviewCount = roomReviewService.getReviewCount(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("room", room);
        result.put("images", images);
        result.put("avgRating", avgRating != null ? avgRating : 0.0);
        result.put("reviewCount", reviewCount);
        
        return Result.success(result);
    }
    
    @GetMapping("/{roomId}/reviews")
    public Result<PageResult<RoomReview>> getRoomReviews(
            @PathVariable Integer roomId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        PageResult<RoomReview> result = roomReviewService.getRoomReviews(roomId, current, size);
        return Result.success(result);
    }
    
    @PostMapping("/{roomId}/reviews")
    public Result<Void> addRoomReview(
            @PathVariable Integer roomId,
            @RequestBody @Valid ReviewCreateDTO dto,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        Room room = roomService.getById(roomId);
        if (room == null) {
            return Result.error("房间不存在");
        }
        
        boolean success = roomReviewService.addReview(userId, roomId, dto.getRating(), dto.getContent());
        return success ? Result.success() : Result.error("添加评论失败");
    }
    
    @GetMapping("/{roomId}/images")
    public Result<List<RoomImage>> getRoomImages(@PathVariable Integer roomId) {
        List<RoomImage> images = roomImageService.getRoomImages(roomId);
        return Result.success(images);
    }
    
    @PostMapping("/{roomId}/images")
    public Result<Void> addRoomImage(
            @PathVariable Integer roomId,
            @RequestParam String imageUrl,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer sortOrder) {
        
        Room room = roomService.getById(roomId);
        if (room == null) {
            return Result.error("房间不存在");
        }
        
        boolean success = roomImageService.addImage(roomId, imageUrl, description, sortOrder);
        return success ? Result.success() : Result.error("添加图片失败");
    }
    
    @DeleteMapping("/images/{imageId}")
    public Result<Void> deleteRoomImage(@PathVariable Integer imageId) {
        boolean success = roomImageService.deleteImage(imageId);
        return success ? Result.success() : Result.error("删除图片失败");
    }
}
