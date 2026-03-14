package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.DemandMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DemandMessageMapper extends BaseMapper<DemandMessage> {
    
    @Select("SELECT m.message_id AS messageId, m.demand_id AS demandId, m.sender_id AS senderId, " +
            "m.receiver_id AS receiverId, m.content, m.is_read AS isRead, m.create_time AS createTime, " +
            "u.username AS senderName, u.avatar AS senderAvatar " +
            "FROM DemandMessage m " +
            "LEFT JOIN [User] u ON m.sender_id = u.user_id " +
            "WHERE m.demand_id = #{demandId} " +
            "ORDER BY m.create_time ASC")
    List<DemandMessage> selectByDemandId(@Param("demandId") Integer demandId);
    
    @Select("SELECT COUNT(*) FROM DemandMessage " +
            "WHERE demand_id = #{demandId} AND receiver_id = #{userId} AND is_read = 0")
    int countUnreadByDemandAndUser(@Param("demandId") Integer demandId, @Param("userId") Integer userId);
}
