package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.CreditEvaluateDTO;
import com.hotelshare.dto.PostStatusDTO;
import com.hotelshare.dto.ShareRecordDTO;
import com.hotelshare.entity.CreditRecord;
import com.hotelshare.entity.SharePost;
import com.hotelshare.entity.UserCredit;
import com.hotelshare.service.PostFavoriteService;
import com.hotelshare.service.PostShareService;
import com.hotelshare.service.SharePostService;
import com.hotelshare.service.UserCreditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private SharePostService sharePostService;
    
    @Autowired
    private PostFavoriteService postFavoriteService;
    
    @Autowired
    private PostShareService postShareService;
    
    @Autowired
    private UserCreditService userCreditService;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }

    @GetMapping
    public Result<PageResult<SharePost>> getPostList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer hotelId) {
        PageResult<SharePost> result = sharePostService.getPostPage(current, size, hotelId);
        return Result.success(result);
    }

    @GetMapping("/{postId}")
    public Result<Map<String, Object>> getPostDetail(@PathVariable Integer postId, HttpServletRequest request) {
        SharePost post = sharePostService.getById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        post.setViewCount(post.getViewCount() == null ? 1 : post.getViewCount() + 1);
        sharePostService.updateById(post);
        
        Map<String, Object> result = new HashMap<>();
        result.put("post", post);
        
        Integer userId = getCurrentUserId(request);
        if (userId != null) {
            result.put("isFavorited", postFavoriteService.isFavorited(userId, postId));
        }
        
        result.put("shareCount", postShareService.getShareCount(postId));
        
        return Result.success(result);
    }

    @PostMapping("/{postId}/favorite")
    public Result<Void> addFavorite(@PathVariable Integer postId, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        SharePost post = sharePostService.getById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        boolean success = postFavoriteService.addFavorite(userId, postId);
        return success ? Result.success() : Result.error("收藏失败");
    }

    @DeleteMapping("/{postId}/favorite")
    public Result<Void> removeFavorite(@PathVariable Integer postId, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        boolean success = postFavoriteService.removeFavorite(userId, postId);
        return success ? Result.success() : Result.error("取消收藏失败");
    }

    @PostMapping("/{postId}/favorite/toggle")
    public Result<Map<String, Object>> toggleFavorite(@PathVariable Integer postId, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        SharePost post = sharePostService.getById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        boolean success = postFavoriteService.toggleFavorite(userId, postId);
        boolean isFavorited = postFavoriteService.isFavorited(userId, postId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("isFavorited", isFavorited);
        result.put("message", isFavorited ? "收藏成功" : "已取消收藏");
        
        return Result.success(result);
    }

    @GetMapping("/favorites")
    public Result<PageResult<SharePost>> getUserFavorites(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        PageResult<SharePost> result = postFavoriteService.getUserFavorites(userId, current, size);
        return Result.success(result);
    }

    @PostMapping("/{postId}/share")
    public Result<Void> recordShare(@PathVariable Integer postId, @RequestBody @Valid ShareRecordDTO dto, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        SharePost post = sharePostService.getById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        String shareType = dto.getShareType() != null ? dto.getShareType() : "link";
        boolean success = postShareService.recordShare(userId, postId, shareType);
        return success ? Result.success() : Result.error("记录分享失败");
    }

    @PutMapping("/{postId}/status")
    public Result<Void> updatePostStatus(@PathVariable Integer postId, @RequestBody @Valid PostStatusDTO dto, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        SharePost post = sharePostService.getById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        if (!post.getUserId().equals(userId)) {
            return Result.error("无权操作此帖子");
        }
        
        post.setStatus(dto.getStatus());
        boolean success = sharePostService.updateById(post);
        return success ? Result.success() : Result.error("更新状态失败");
    }

    @GetMapping("/credit/{userId}")
    public Result<UserCredit> getUserCredit(@PathVariable Integer userId) {
        UserCredit credit = userCreditService.getUserCredit(userId);
        return Result.success(credit);
    }

    @GetMapping("/credit/{userId}/records")
    public Result<PageResult<CreditRecord>> getCreditRecords(
            @PathVariable Integer userId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        PageResult<CreditRecord> result = userCreditService.getCreditRecords(userId, current, size);
        return Result.success(result);
    }

    @PostMapping("/credit/evaluate")
    public Result<Void> evaluateUser(@RequestBody @Valid CreditEvaluateDTO dto, HttpServletRequest request) {
        Integer fromUserId = getCurrentUserId(request);
        
        userCreditService.updateCreditAfterMatch(dto.getUserId(), fromUserId, dto.getIsPositive());
        return Result.success();
    }
}
