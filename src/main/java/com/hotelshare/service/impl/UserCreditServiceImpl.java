package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.entity.CreditRecord;
import com.hotelshare.entity.UserCredit;
import com.hotelshare.mapper.CreditRecordMapper;
import com.hotelshare.mapper.UserCreditMapper;
import com.hotelshare.service.UserCreditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class UserCreditServiceImpl extends ServiceImpl<UserCreditMapper, UserCredit> implements UserCreditService {

    @Autowired
    private UserCreditMapper userCreditMapper;
    
    @Autowired
    private CreditRecordMapper creditRecordMapper;

    @Override
    public UserCredit getUserCredit(Integer userId) {
        UserCredit credit = userCreditMapper.getByUserId(userId);
        if (credit == null) {
            initUserCredit(userId);
            credit = userCreditMapper.getByUserId(userId);
        }
        return credit;
    }

    @Override
    public void initUserCredit(Integer userId) {
        UserCredit credit = userCreditMapper.getByUserId(userId);
        if (credit == null) {
            credit = new UserCredit();
            credit.setUserId(userId);
            credit.setTotalCredit(100);
            credit.setPositiveCount(0);
            credit.setNegativeCount(0);
            credit.setUpdateTime(new Date());
            save(credit);
        }
    }

    @Override
    @Transactional
    public void addCredit(Integer userId, Integer fromUserId, Integer creditType, Integer relatedType, Integer relatedId, String description, Integer change) {
        CreditRecord record = new CreditRecord();
        record.setUserId(userId);
        record.setFromUserId(fromUserId);
        record.setCreditType(creditType);
        record.setRelatedType(relatedType);
        record.setRelatedId(relatedId);
        record.setDescription(description);
        record.setCreditChange(change);
        record.setCreateTime(new Date());
        creditRecordMapper.insert(record);
        
        UserCredit credit = getUserCredit(userId);
        credit.setTotalCredit(credit.getTotalCredit() + change);
        if (change > 0) {
            credit.setPositiveCount(credit.getPositiveCount() + 1);
        } else {
            credit.setNegativeCount(credit.getNegativeCount() + 1);
        }
        credit.setUpdateTime(new Date());
        updateById(credit);
    }

    @Override
    public PageResult<CreditRecord> getCreditRecords(Integer userId, Long current, Long size) {
        Page<CreditRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<CreditRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CreditRecord::getUserId, userId)
               .orderByDesc(CreditRecord::getCreateTime);
        
        Page<CreditRecord> recordPage = creditRecordMapper.selectPage(page, wrapper);
        return new PageResult<>(recordPage.getRecords(), recordPage.getTotal(), current, size);
    }

    @Override
    @Transactional
    public void updateCreditAfterMatch(Integer userId, Integer partnerId, boolean isPositive) {
        int change = isPositive ? 5 : -5;
        String description = isPositive ? "拼房评价良好" : "拼房评价不佳";
        
        addCredit(userId, partnerId, 1, 1, null, description, change);
    }
}
