package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.ShareRequest;

import java.util.List;
import java.util.Map;

public interface ShareRequestService extends IService<ShareRequest> {
    PageResult<ShareRequest> getRequestPage(Long current, Long size, Integer status);
    Map<String, Object> getMatchRateStats();
    List<ShareRequest> getRequestsByUserId(Integer userId);
}
