package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.entity.User;
import com.hotelshare.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Value("${file.upload.path:uploads}")
    private String uploadPath;
    
    @Value("${file.upload.max-size:10485760}")
    private long maxFileSize;
    
    @Autowired
    private UserService userService;

    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        if (file.getSize() > maxFileSize) {
            return Result.error("文件大小超过限制（最大10MB）");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }
        
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String newFilename = "avatar_" + UUID.randomUUID().toString().replace("-", "") + extension;
            
            Path avatarDir = Paths.get(uploadPath, "avatars");
            if (!Files.exists(avatarDir)) {
                Files.createDirectories(avatarDir);
            }
            
            Path filePath = avatarDir.resolve(newFilename);
            file.transferTo(filePath.toFile());
            
            String avatarUrl = "/hotel-share/uploads/avatars/" + newFilename;
            
            Integer userId = (Integer) request.getAttribute("userId");
            User user = userService.getById(userId);
            if (user != null) {
                user.setAvatar(avatarUrl);
                userService.updateById(user);
            }
            
            Map<String, String> result = new HashMap<>();
            result.put("url", avatarUrl);
            result.put("filename", newFilename);
            
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/hotel-image")
    public Result<Map<String, String>> uploadHotelImage(@RequestParam("file") MultipartFile file, @RequestParam(required = false) Integer hotelId) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        if (file.getSize() > maxFileSize) {
            return Result.error("文件大小超过限制（最大10MB）");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }
        
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String newFilename = "hotel_" + (hotelId != null ? hotelId + "_" : "") + UUID.randomUUID().toString().replace("-", "") + extension;
            
            Path hotelDir = Paths.get(uploadPath, "hotels");
            if (!Files.exists(hotelDir)) {
                Files.createDirectories(hotelDir);
            }
            
            Path filePath = hotelDir.resolve(newFilename);
            file.transferTo(filePath.toFile());
            
            String imageUrl = "/hotel-share/uploads/hotels/" + newFilename;
            
            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", newFilename);
            
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/room-image")
    public Result<Map<String, String>> uploadRoomImage(@RequestParam("file") MultipartFile file, @RequestParam(required = false) Integer roomId) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        if (file.getSize() > maxFileSize) {
            return Result.error("文件大小超过限制（最大10MB）");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }
        
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String newFilename = "room_" + (roomId != null ? roomId + "_" : "") + UUID.randomUUID().toString().replace("-", "") + extension;
            
            Path roomDir = Paths.get(uploadPath, "rooms");
            if (!Files.exists(roomDir)) {
                Files.createDirectories(roomDir);
            }
            
            Path filePath = roomDir.resolve(newFilename);
            file.transferTo(filePath.toFile());
            
            String imageUrl = "/hotel-share/uploads/rooms/" + newFilename;
            
            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", newFilename);
            
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}
