package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.CreditRecord;
import com.hotelshare.entity.UserCredit;

public interface UserCreditService extends IService<UserCredit> {
    UserCredit getUserCredit(Integer userId);
    void initUserCredit(Integer userId);
    void addCredit(Integer userId, Integer fromUserId, Integer creditType, Integer relatedType, Integer relatedId, String description, Integer change);
    PageResult<CreditRecord> getCreditRecords(Integer userId, Long current, Long size);
    void updateCreditAfterMatch(Integer userId, Integer partnerId, boolean isPositive);
}
