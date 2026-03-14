package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.PostFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PostFavoriteMapper extends BaseMapper<PostFavorite> {
    
    @Select("SELECT COUNT(*) FROM PostFavorite WHERE user_id = #{userId} AND post_id = #{postId}")
    int countByUserAndPost(@Param("userId") Integer userId, @Param("postId") Integer postId);
    
    @Select("SELECT * FROM PostFavorite WHERE user_id = #{userId} AND post_id = #{postId}")
    PostFavorite getByUserAndPost(@Param("userId") Integer userId, @Param("postId") Integer postId);
}
