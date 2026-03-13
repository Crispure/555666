package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Comment;
import com.hotelshare.entity.User;
import com.hotelshare.mapper.CommentMapper;
import com.hotelshare.service.CommentService;
import com.hotelshare.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private UserService userService;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public PageResult<Comment> getCommentsByPostId(Integer postId, Long current, Long size, String sortBy) {
        long offset = (current - 1) * size;
        List<Comment> comments = commentMapper.selectCommentsByPostId(postId, offset, size);
        long total = commentMapper.countByPostId(postId);
        
        if (comments == null || comments.isEmpty()) {
            return new PageResult<>(0L, current, size, new ArrayList<>());
        }
        
        Set<Integer> userIds = comments.stream()
                .map(Comment::getUserId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            if (users != null && !users.isEmpty()) {
                Map<Integer, String> userMap = users.stream()
                        .filter(u -> u.getUserId() != null && u.getUsername() != null)
                        .collect(Collectors.toMap(User::getUserId, User::getUsername));
                
                comments.forEach(comment -> {
                    comment.setUsername(userMap.get(comment.getUserId()));
                    if (comment.getLikeCount() == null) {
                        comment.setLikeCount(0);
                    }
                });
            }
        }
        
        return new PageResult<>(total, current, size, comments);
    }

    @Override
    public List<Comment> getRepliesByParentId(Integer parentId) {
        List<Comment> replies = commentMapper.selectRepliesByParentId(parentId);
        
        if (replies == null || replies.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<Integer> userIds = replies.stream()
                .map(Comment::getUserId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            if (users != null && !users.isEmpty()) {
                Map<Integer, String> userMap = users.stream()
                        .filter(u -> u.getUserId() != null && u.getUsername() != null)
                        .collect(Collectors.toMap(User::getUserId, User::getUsername));
                
                replies.forEach(reply -> {
                    reply.setUsername(userMap.get(reply.getUserId()));
                    if (reply.getLikeCount() == null) {
                        reply.setLikeCount(0);
                    }
                });
            }
        }
        
        return replies;
    }
}
