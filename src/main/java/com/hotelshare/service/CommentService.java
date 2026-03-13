package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Comment;

import java.util.List;

public interface CommentService extends IService<Comment> {
    PageResult<Comment> getCommentsByPostId(Integer postId, Long current, Long size, String sortBy);
    List<Comment> getRepliesByParentId(Integer parentId);
}
