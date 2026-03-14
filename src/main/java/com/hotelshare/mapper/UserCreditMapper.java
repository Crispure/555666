package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.UserCredit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserCreditMapper extends BaseMapper<UserCredit> {
    
    @Select("SELECT * FROM UserCredit WHERE user_id = #{userId}")
    UserCredit getByUserId(@Param("userId") Integer userId);
}
