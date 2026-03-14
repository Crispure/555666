package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Report;

import java.util.List;
import java.util.Map;

public interface ReportService extends IService<Report> {
    
    boolean submitReport(Integer reporterId, Integer reportedUserId, Integer reportType, 
                        Integer relatedId, Integer reason, String description);
    
    boolean hasReported(Integer reporterId, Integer reportType, Integer relatedId);
    
    List<Map<String, Object>> getAllReports();
    
    PageResult<Map<String, Object>> getReportPage(Long current, Long size, Integer status);
    
    boolean handleReport(Integer reportId, Integer status, String handleResult, Integer handlerId);
}
