package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    @Select("SELECT * FROM [Comment] WHERE post_id = #{postId} AND (parent_id IS NULL OR parent_id = 0) ORDER BY create_time DESC OFFSET #{offset} ROWS FETCH NEXT #{size} ROWS ONLY")
    List<Comment> selectCommentsByPostId(@Param("postId") Integer postId, @Param("offset") long offset, @Param("size") long size);
    
    @Select("SELECT COUNT(*) FROM [Comment] WHERE post_id = #{postId} AND (parent_id IS NULL OR parent_id = 0)")
    long countByPostId(@Param("postId") Integer postId);
    
    @Select("SELECT * FROM [Comment] WHERE parent_id = #{parentId} ORDER BY create_time ASC")
    List<Comment> selectRepliesByParentId(@Param("parentId") Integer parentId);
}
