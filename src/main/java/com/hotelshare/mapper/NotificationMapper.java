package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
    
    @Select("SELECT * FROM [Notification] WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Notification> selectByUserId(@Param("userId") Integer userId);
    
    @Select("SELECT COUNT(*) FROM [Notification] WHERE user_id = #{userId} AND is_read = 0")
    int countUnread(@Param("userId") Integer userId);
    
    @Update("UPDATE [Notification] SET is_read = 1 WHERE notification_id = #{notificationId}")
    int markAsRead(@Param("notificationId") Integer notificationId);
    
    @Update("UPDATE [Notification] SET is_read = 1 WHERE user_id = #{userId}")
    int markAllAsRead(@Param("userId") Integer userId);
}
