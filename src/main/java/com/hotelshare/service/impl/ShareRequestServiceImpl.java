package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.ShareRequest;
import com.hotelshare.mapper.ShareRequestMapper;
import com.hotelshare.service.ShareRequestService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShareRequestServiceImpl extends ServiceImpl<ShareRequestMapper, ShareRequest> implements ShareRequestService {

    @Override
    public PageResult<ShareRequest> getRequestPage(Long current, Long size, Integer status) {
        LambdaQueryWrapper<ShareRequest> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(ShareRequest::getStatus, status);
        }
        
        wrapper.orderByDesc(ShareRequest::getCreateTime);
        
        Page<ShareRequest> page = page(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }

    @Override
    public Map<String, Object> getMatchRateStats() {
        long totalRequests = count();
        long pendingCount = count(new LambdaQueryWrapper<ShareRequest>().eq(ShareRequest::getStatus, 0));
        long matchedCount = count(new LambdaQueryWrapper<ShareRequest>().eq(ShareRequest::getStatus, 1));
        long completedCount = count(new LambdaQueryWrapper<ShareRequest>().eq(ShareRequest::getStatus, 2));
        long cancelledCount = count(new LambdaQueryWrapper<ShareRequest>().eq(ShareRequest::getStatus, 3));

        double matchRate = totalRequests > 0 ? (double) matchedCount / totalRequests * 100 : 0;
        double completionRate = totalRequests > 0 ? (double) completedCount / totalRequests * 100 : 0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRequests", totalRequests);
        stats.put("pendingCount", pendingCount);
        stats.put("matchedCount", matchedCount);
        stats.put("completedCount", completedCount);
        stats.put("cancelledCount", cancelledCount);
        stats.put("matchRate", Math.round(matchRate * 100) / 100.0);
        stats.put("completionRate", Math.round(completionRate * 100) / 100.0);

        return stats;
    }

    @Override
    public List<ShareRequest> getRequestsByUserId(Integer userId) {
        LambdaQueryWrapper<ShareRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareRequest::getUserId, userId);
        wrapper.orderByDesc(ShareRequest::getCreateTime);
        return list(wrapper);
    }
}
