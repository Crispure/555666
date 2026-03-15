package com.hotelshare.service.impl;

import com.hotelshare.entity.User;
import com.hotelshare.mapper.UserMapper;
import com.hotelshare.service.CreditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditServiceImpl implements CreditService {
    
    private static final Logger logger = LoggerFactory.getLogger(CreditServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public int getUserCreditScore(Integer userId) {
        logger.info("获取用户信用分: userId={}", userId);
        if (userId == null) {
            logger.warn("userId 为 null，返回默认信用分");
            return DEFAULT_CREDIT;
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            logger.warn("用户不存在: userId={}", userId);
            return 0;
        }
        Integer creditScore = user.getCreditScore();
        logger.info("查询到用户信用分: userId={}, creditScore={}", userId, creditScore);
        return creditScore != null ? creditScore : DEFAULT_CREDIT;
    }

    @Override
    @Transactional
    public boolean updateUserCredit(Integer userId, CreditAction action) {
        return updateUserCredit(userId, action.getDelta());
    }

    @Override
    @Transactional
    public boolean updateUserCredit(Integer userId, int delta) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            logger.warn("用户不存在，无法更新信用分: userId={}", userId);
            return false;
        }
        
        int currentScore = user.getCreditScore() != null ? user.getCreditScore() : DEFAULT_CREDIT;
        int newScore = Math.max(MIN_CREDIT, Math.min(MAX_CREDIT, currentScore + delta));
        
        user.setCreditScore(newScore);
        int updated = userMapper.updateById(user);
        
        if (updated > 0) {
            logger.info("信用分更新成功: userId={}, 变化={}, 新分数={}", userId, delta, newScore);
            return true;
        }
        return false;
    }

    @Override
    public boolean isUserEligibleForMatching(Integer userId) {
        int creditScore = getUserCreditScore(userId);
        boolean eligible = creditScore >= CREDIT_THRESHOLD;
        if (!eligible) {
            logger.info("用户信用分不足，无法参与匹配: userId={}, creditScore={}", userId, creditScore);
        }
        return eligible;
    }
}
