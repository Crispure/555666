package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.Report;
import com.hotelshare.mapper.ReportMapper;
import com.hotelshare.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {
    
    @Autowired
    private ReportMapper reportMapper;

    @Override
    public boolean submitReport(Integer reporterId, Integer reportedUserId, Integer reportType, 
                               Integer relatedId, Integer reason, String description) {
        if (hasReported(reporterId, reportType, relatedId)) {
            return false;
        }
        
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setReportedUserId(reportedUserId);
        report.setReportType(reportType);
        report.setRelatedId(relatedId);
        report.setReason(reason);
        report.setDescription(description);
        report.setStatus(0);
        
        return save(report);
    }

    @Override
    public boolean hasReported(Integer reporterId, Integer reportType, Integer relatedId) {
        return reportMapper.countByReporterAndType(reporterId, reportType, relatedId) > 0;
    }

    @Override
    public List<Map<String, Object>> getAllReports() {
        return reportMapper.selectAllWithUserInfo();
    }

    @Override
    public PageResult<Map<String, Object>> getReportPage(Long current, Long size, Integer status) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        
        wrapper.orderByDesc(Report::getCreateTime);
        
        Page<Report> page = new Page<>(current, size);
        Page<Report> result = page(page, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream()
            .map(report -> {
                Map<String, Object> map = new HashMap<>();
                map.put("reportId", report.getReportId());
                map.put("reporterId", report.getReporterId());
                map.put("reportedUserId", report.getReportedUserId());
                map.put("reportType", report.getReportType());
                map.put("relatedId", report.getRelatedId());
                map.put("reason", report.getReason());
                map.put("description", report.getDescription());
                map.put("status", report.getStatus());
                map.put("createTime", report.getCreateTime());
                return map;
            })
            .collect(Collectors.toList());
        
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public boolean handleReport(Integer reportId, Integer status, String handleResult, Integer handlerId) {
        Report report = getById(reportId);
        if (report == null) {
            return false;
        }
        
        report.setStatus(status);
        report.setHandleResult(handleResult);
        report.setHandlerId(handlerId);
        report.setHandleTime(new Date());
        
        return updateById(report);
    }
}
