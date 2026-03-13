package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.ShareMatch;

import java.util.List;

public interface ShareMatchService extends IService<ShareMatch> {
    List<ShareMatch> getReceivedRequests(Integer userId);
}
