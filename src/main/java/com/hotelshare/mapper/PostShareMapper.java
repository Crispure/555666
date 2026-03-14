package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.PostShare;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PostShareMapper extends BaseMapper<PostShare> {
    
    @Select("SELECT COUNT(*) FROM PostShare WHERE post_id = #{postId}")
    int countByPost(@Param("postId") Integer postId);
}
