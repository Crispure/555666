package com.hotelshare.controller;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.entity.SharePost;
import com.hotelshare.service.SharePostService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sharepost")
public class SharePostController {
    
    @Autowired
    private SharePostService postService;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }

    @GetMapping("/list")
    public Result<List<SharePost>> getPostList() {
        List<SharePost> posts = postService.getPostList();
        return Result.success(posts);
    }

    @GetMapping("/page")
    public Result<PageResult<SharePost>> getPostPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer hotelId) {
        
        PageResult<SharePost> result = postService.getPostPage(current, size, hotelId);
        return Result.success(result);
    }

    @GetMapping("/{postId}")
    public Result<Map<String, Object>> getPostDetail(@PathVariable Integer postId) {
        SharePost post = postService.getPostDetail(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("post", post);
        result.put("imageList", post.getImageList());
        
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<List<SharePost>> getMyPosts(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        List<SharePost> posts = postService.getUserPosts(userId);
        return Result.success(posts);
    }

    @PostMapping("/{postId}/like")
    public Result<Void> toggleLike(@PathVariable Integer postId, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        boolean success = postService.toggleLike(postId, userId);
        return success ? Result.success() : Result.error("操作失败");
    }

    @DeleteMapping("/{postId}")
    public Result<Void> deletePost(@PathVariable Integer postId, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        boolean success = postService.deletePost(postId, userId);
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/{postId}/top")
    public Result<Void> topPost(
            @PathVariable Integer postId,
            @RequestParam boolean isTop,
            HttpServletRequest request) {
        
        Integer userId = getCurrentUserId(request);
        boolean success = postService.topPost(postId, userId, isTop);
        return success ? Result.success() : Result.error("操作失败");
    }
}
