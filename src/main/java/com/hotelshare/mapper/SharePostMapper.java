package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotelshare.entity.SharePost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SharePostMapper extends BaseMapper<SharePost> {
    
    @Select("SELECT p.*, u.username, u.avatar, " +
            "d.hotel_id, d.room_id, d.check_in_date, d.check_out_date, d.max_budget, " +
            "d.gender_requirement, d.status as demand_status, d.remark, " +
            "h.hotel_name, r.room_type " +
            "FROM SharePost p " +
            "LEFT JOIN [User] u ON p.user_id = u.user_id " +
            "LEFT JOIN ShareDemand d ON p.demand_id = d.demand_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE p.status = 1 " +
            "ORDER BY p.is_top DESC, p.create_time DESC")
    List<SharePost> selectPostsWithDetail();
    
    @Select("SELECT p.*, u.username, u.avatar " +
            "FROM SharePost p " +
            "LEFT JOIN [User] u ON p.user_id = u.user_id " +
            "WHERE p.post_id = #{postId}")
    SharePost selectDetailById(@Param("postId") Integer postId);
    
    @Select("SELECT p.*, u.username, u.avatar " +
            "FROM SharePost p " +
            "LEFT JOIN [User] u ON p.user_id = u.user_id " +
            "WHERE p.user_id = #{userId} " +
            "ORDER BY p.create_time DESC")
    List<SharePost> selectByUserId(@Param("userId") Integer userId);
    
    @Select("<script>" +
            "SELECT p.*, u.username, u.avatar, h.hotel_name " +
            "FROM SharePost p " +
            "LEFT JOIN [User] u ON p.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON p.hotel_id = h.hotel_id " +
            "WHERE p.status = 1 " +
            "<if test='hotelId != null'> AND p.hotel_id = #{hotelId} </if>" +
            "</script>")
    IPage<SharePost> selectPostsWithDetailPage(Page<SharePost> page, @Param("hotelId") Integer hotelId);
    
    @Update("UPDATE SharePost SET view_count = view_count + 1 WHERE post_id = #{postId}")
    int incrementViewCount(@Param("postId") Integer postId);
    
    @Update("UPDATE SharePost SET like_count = like_count + #{delta} WHERE post_id = #{postId}")
    int updateLikeCount(@Param("postId") Integer postId, @Param("delta") int delta);
    
    @Update("UPDATE SharePost SET comment_count = comment_count + #{delta} WHERE post_id = #{postId}")
    int updateCommentCount(@Param("postId") Integer postId, @Param("delta") int delta);
}
