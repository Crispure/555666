package com.hotelshare.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.CommentCreateDTO;
import com.hotelshare.dto.PostCreateDTO;
import com.hotelshare.entity.Comment;
import com.hotelshare.entity.SharePost;
import com.hotelshare.entity.User;
import com.hotelshare.service.CommentService;
import com.hotelshare.service.HotelService;
import com.hotelshare.service.ShareDemandService;
import com.hotelshare.service.SharePostService;
import com.hotelshare.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class SocialController {

    @Autowired
    private SharePostService sharePostService;
    
    @Autowired
    private ShareDemandService shareDemandService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private HotelService hotelService;

    private static final String UPLOAD_DIR = "uploads/";

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }

    @PostMapping("/post/create")
    public Result<SharePost> createPost(@Valid @RequestBody PostCreateDTO createDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        String title = createDTO.getTitle();
        if (title == null || title.trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (title.length() < 5) {
            return Result.error("标题至少需要5个字");
        }
        if (title.length() > 50) {
            return Result.error("标题最多50个字");
        }

        String content = createDTO.getContent();
        if (content == null || content.trim().isEmpty()) {
            return Result.error("内容不能为空");
        }
        if (content.length() < 10) {
            return Result.error("内容至少需要10个字");
        }
        if (content.length() > 2000) {
            return Result.error("内容最多2000个字");
        }

        try {
            SharePost post = new SharePost();
            post.setUserId(userId);
            post.setTitle(title.trim());
            post.setContent(content.trim());
            post.setHotelId(createDTO.getHotelId());
            post.setViewCount(0);
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setStatus(1);
            post.setIsTop(0);
            if (createDTO.getCheckInDate() != null) {
                post.setCheckInDate(java.sql.Date.valueOf(createDTO.getCheckInDate()));
            }
            if (createDTO.getCheckOutDate() != null) {
                post.setCheckOutDate(java.sql.Date.valueOf(createDTO.getCheckOutDate()));
            }
            if (createDTO.getGenderRequirement() != null) {
                post.setGenderRequirement(createDTO.getGenderRequirement());
            }

            boolean saved = sharePostService.save(post);
            if (!saved) {
                return Result.error("保存失败，请稍后重试");
            }

            return Result.success(post);
        } catch (Exception e) {
            return Result.error("发布失败: " + e.getMessage());
        }
    }

    @GetMapping("/post/list")
    public Result<PageResult<SharePost>> getPostList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer hotelId) {

        PageResult<SharePost> result = sharePostService.getPostPage(current, size, hotelId);
        return Result.success(result);
    }

    @GetMapping("/post/{id}")
    public Result<SharePost> getPostById(@PathVariable Integer id) {
        SharePost post = sharePostService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        post.setViewCount(post.getViewCount() + 1);
        sharePostService.updateById(post);
        
        User user = userService.getById(post.getUserId());
        if (user != null) {
            post.setUsername(user.getUsername());
        }

        return Result.success(post);
    }

    @PostMapping("/post/{id}/like")
    public Result<Void> likePost(@PathVariable Integer id, HttpServletRequest request) {
        SharePost post = sharePostService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        post.setLikeCount(post.getLikeCount() + 1);
        sharePostService.updateById(post);

        return Result.success();
    }

    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        SharePost post = sharePostService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        if (!post.getUserId().equals(userId)) {
            return Result.error("无权删除此帖子");
        }

        post.setStatus(2);
        boolean updated = sharePostService.updateById(post);

        return updated ? Result.success() : Result.error("删除失败");
    }

    @PostMapping("/comment/create")
    public Result<Comment> createComment(@Valid @RequestBody CommentCreateDTO createDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        Comment comment = new Comment();
        comment.setPostId(createDTO.getPostId());
        comment.setUserId(userId);
        comment.setContent(createDTO.getContent());
        comment.setParentId(createDTO.getParentId());

        boolean saved = commentService.save(comment);
        if (!saved) {
            return Result.error("评论失败");
        }

        SharePost post = sharePostService.getById(createDTO.getPostId());
        if (post != null) {
            post.setCommentCount(post.getCommentCount() + 1);
            sharePostService.updateById(post);
        }

        return Result.success(comment);
    }

    @GetMapping("/post/{id}/comments")
    public Result<PageResult<Comment>> getCommentsByPostId(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(defaultValue = "newest") String sortBy) {
        PageResult<Comment> result = commentService.getCommentsByPostId(id, current, size, sortBy);
        return Result.success(result);
    }

    
    @DeleteMapping("/comment/{id}")
    public Result<Void> deleteComment(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        
        Comment comment = commentService.getById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        
        if (!comment.getUserId().equals(userId)) {
            return Result.error("无权删除此评论");
        }
        
        boolean deleted = commentService.removeById(id);
        
        if (deleted) {
            SharePost post = sharePostService.getById(comment.getPostId());
            if (post != null && post.getCommentCount() > 0) {
                post.setCommentCount(post.getCommentCount() - 1);
                sharePostService.updateById(post);
            }
        }
        
        return deleted ? Result.success() : Result.error("删除失败");
    }

    @PostMapping("/comment/{id}/like")
    public Result<Comment> likeComment(@PathVariable Integer id) {
        Comment comment = commentService.getById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        
        if (comment.getLikeCount() == null) {
            comment.setLikeCount(0);
        }
        comment.setLikeCount(comment.getLikeCount() + 1);
        commentService.updateById(comment);
        
        return Result.success(comment);
    }

    @GetMapping("/comment/{id}/replies")
    public Result<List<Comment>> getCommentReplies(@PathVariable Integer id) {
        List<Comment> replies = commentService.getRepliesByParentId(id);
        return Result.success(replies);
    }

    @PostMapping("/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        try {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;

            Path path = Paths.get(UPLOAD_DIR + filename);
            Files.write(path, file.getBytes());

            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/" + filename);

            return Result.success(result);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
