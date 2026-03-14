package com.hotelshare.controller;

import com.hotelshare.common.Result;
import com.hotelshare.dto.ReportDTO;
import com.hotelshare.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @PostMapping("/submit")
    public Result<Void> submitReport(@Valid @RequestBody ReportDTO reportDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        if (reportService.hasReported(userId, reportDTO.getReportType(), reportDTO.getRelatedId())) {
            return Result.error("您已经举报过该内容");
        }
        
        boolean success = reportService.submitReport(
            userId,
            reportDTO.getReportedUserId(),
            reportDTO.getReportType(),
            reportDTO.getRelatedId(),
            reportDTO.getReason(),
            reportDTO.getDescription()
        );
        
        return success ? Result.success() : Result.error("举报提交失败");
    }
    
    @GetMapping("/check")
    public Result<Map<String, Object>> checkReported(
            @RequestParam Integer reportType,
            @RequestParam Integer relatedId,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        boolean hasReported = reportService.hasReported(userId, reportType, relatedId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("hasReported", hasReported);
        
        return Result.success(data);
    }
}
