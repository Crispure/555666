package com.hotelshare.mapper;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotelshare.entity.ShareDemand;

@Mapper
public interface ShareDemandMapper extends BaseMapper<ShareDemand> {
    
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.status = #{status} " +
            "ORDER BY d.create_time DESC")
    List<ShareDemand> selectByStatus(@Param("status") Integer status);
    
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.user_id = #{userId} " +
            "ORDER BY d.create_time DESC")
    List<ShareDemand> selectByUserId(@Param("userId") Integer userId);
    
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.hotel_id = #{hotelId} AND d.status = 0 " +
            "ORDER BY d.create_time DESC")
    List<ShareDemand> selectByHotelId(@Param("hotelId") Integer hotelId);
    
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.hotel_id = #{hotelId} " +
            "AND d.check_in_date >= #{checkInDate} " +
            "AND d.check_out_date <= #{checkOutDate} " +
            "AND d.status = 0 " +
            "ORDER BY d.create_time DESC")
    List<ShareDemand> selectByHotelAndDateRange(
            @Param("hotelId") Integer hotelId,
            @Param("checkInDate") Date checkInDate,
            @Param("checkOutDate") Date checkOutDate);
    
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.hotel_id = #{hotelId} " +
            "AND d.check_in_date >= #{checkInDate} " +
            "AND d.check_out_date <= #{checkOutDate} " +
            "AND d.gender_requirement = #{genderRequirement} " +
            "AND d.status = 0 " +
            "ORDER BY d.create_time DESC")
    List<ShareDemand> selectByConditions(
            @Param("hotelId") Integer hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("genderRequirement") Integer genderRequirement);
    
    /**
     * 查询需求池列表（只查询状态为寻找中的需求）
     * 包含酒店图片信息，支持搜索
     * 使用XML配置
     */
    IPage<ShareDemand> selectDemandPool(Page<ShareDemand> page,
            @Param("keyword") String keyword,
            @Param("genderRequirement") Integer genderRequirement,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
    
    /**
     * 查询需求详情（包含完整信息）
     */
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, u.bio, " +
            "h.hotel_name AS hotelName, h.hotel_image AS hotelImage, h.hotel_address AS hotelAddress, h.hotel_description AS hotelDescription, " +
            "r.room_type AS roomType, r.price AS roomPrice, r.max_people AS roomMaxPeople, r.description AS roomDescription " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.demand_id = #{demandId}")
    ShareDemand selectDemandDetailById(@Param("demandId") Integer demandId);
    
    /**
     * 查询需求详情（用于Service层，别名方法）
     */
    default ShareDemand selectDetailById(Integer demandId) {
        return selectDemandDetailById(demandId);
    }
    
    /**
     * 查找匹配的需求
     */
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.hotel_id = #{hotelId} " +
            "AND d.check_in_date >= #{checkInDate} " +
            "AND d.check_out_date <= #{checkOutDate} " +
            "AND d.status = 0 " +
            "ORDER BY d.create_time DESC")
    List<ShareDemand> findMatchingDemands(
            @Param("hotelId") Integer hotelId,
            @Param("checkInDate") Date checkInDate,
            @Param("checkOutDate") Date checkOutDate,
            @Param("excludeUserId") Integer excludeUserId);
    
    /**
     * 查询需求详情（分页）
     */
    @Select("SELECT d.demand_id AS demandId, d.user_id AS userId, d.hotel_id AS hotelId, d.room_id AS roomId, " +
            "d.check_in_date AS checkInDate, d.check_out_date AS checkOutDate, d.max_budget AS maxBudget, " +
            "d.gender_requirement AS genderRequirement, d.status AS status, d.remark, d.min_people AS minPeople, " +
            "d.max_people AS maxPeople, d.current_people AS currentPeople, d.create_time AS createTime, d.update_time AS updateTime, " +
            "u.username, u.avatar, u.credit_score AS creditScore, h.hotel_name AS hotelName, r.room_type AS roomType " +
            "FROM ShareDemand d " +
            "LEFT JOIN [User] u ON d.user_id = u.user_id " +
            "LEFT JOIN Hotel h ON d.hotel_id = h.hotel_id " +
            "LEFT JOIN Room r ON d.room_id = r.room_id " +
            "WHERE d.status = 0 " +
            "AND d.hotel_id = #{hotelId} " +
            "AND d.check_in_date >= #{checkInDate} " +
            "AND d.check_out_date <= #{checkOutDate} " +
            "AND d.gender_requirement = #{genderRequirement} " +
            "ORDER BY d.create_time DESC")
    IPage<ShareDemand> selectDemandsWithDetail(
            Page<ShareDemand> page,
            @Param("hotelId") Integer hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("genderRequirement") Integer genderRequirement);
}
