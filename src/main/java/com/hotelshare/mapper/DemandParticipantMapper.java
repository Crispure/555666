package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.DemandParticipant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DemandParticipantMapper extends BaseMapper<DemandParticipant> {
    
    @Select("SELECT p.participant_id AS participantId, p.demand_id AS demandId, p.user_id AS userId, " +
            "p.remark, p.status, p.join_time AS joinTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore " +
            "FROM DemandParticipant p " +
            "LEFT JOIN [User] u ON p.user_id = u.user_id " +
            "WHERE p.demand_id = #{demandId} AND p.status != 2 " +
            "ORDER BY p.join_time ASC")
    List<DemandParticipant> selectByDemandId(@Param("demandId") Integer demandId);
    
    @Select("SELECT COUNT(*) FROM DemandParticipant " +
            "WHERE demand_id = #{demandId} AND status != 2")
    int countByDemandId(@Param("demandId") Integer demandId);
    
    @Select("SELECT participant_id AS participantId, demand_id AS demandId, user_id AS userId, " +
            "remark, status, join_time AS joinTime " +
            "FROM DemandParticipant " +
            "WHERE demand_id = #{demandId} AND user_id = #{userId}")
    DemandParticipant selectByDemandAndUser(@Param("demandId") Integer demandId, @Param("userId") Integer userId);
    
    @Select("SELECT p.participant_id AS participantId, p.demand_id AS demandId, p.user_id AS userId, " +
            "p.remark, p.status, p.join_time AS joinTime " +
            "FROM DemandParticipant p " +
            "WHERE p.user_id = #{userId} AND p.status != 2 " +
            "ORDER BY p.join_time DESC")
    List<DemandParticipant> selectByUserId(@Param("userId") Integer userId);
}
