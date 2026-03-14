package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper extends BaseMapper<Report> {
    
    @Select("SELECT r.*, " +
            "u1.username as reporter_name, " +
            "u2.username as reported_user_name " +
            "FROM [Report] r " +
            "LEFT JOIN [User] u1 ON r.reporter_id = u1.user_id " +
            "LEFT JOIN [User] u2 ON r.reported_user_id = u2.user_id " +
            "ORDER BY r.create_time DESC")
    List<Map<String, Object>> selectAllWithUserInfo();
    
    @Select("SELECT COUNT(*) FROM [Report] WHERE reporter_id = #{reporterId} AND report_type = #{reportType} AND related_id = #{relatedId}")
    int countByReporterAndType(@Param("reporterId") Integer reporterId, 
                               @Param("reportType") Integer reportType, 
                               @Param("relatedId") Integer relatedId);
}
