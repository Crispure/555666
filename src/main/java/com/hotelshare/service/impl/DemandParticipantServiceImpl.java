package com.hotelshare.service.impl;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.entity.DemandParticipant;
import com.hotelshare.entity.Notification;
import com.hotelshare.entity.ShareDemand;
import com.hotelshare.mapper.DemandParticipantMapper;
import com.hotelshare.mapper.ShareDemandMapper;
import com.hotelshare.service.CreditService;
import com.hotelshare.service.DemandParticipantService;
import com.hotelshare.service.NotificationService;

@Service
public class DemandParticipantServiceImpl extends ServiceImpl<DemandParticipantMapper, DemandParticipant> implements DemandParticipantService {
    
    private static final Logger logger = LoggerFactory.getLogger(DemandParticipantServiceImpl.class);
    
    @Autowired
    private DemandParticipantMapper participantMapper;
    
    @Autowired
    private ShareDemandMapper demandMapper;
    
    @Autowired
    private CreditService creditService;
    
    @Autowired
    private NotificationService notificationService;

    @Override
    public List<DemandParticipant> getParticipantsByDemandId(Integer demandId) {
        return participantMapper.selectByDemandId(demandId);
    }

    @Override
    public int getParticipantCount(Integer demandId) {
        return participantMapper.countByDemandId(demandId);
    }

    @Override
    public boolean hasJoined(Integer demandId, Integer userId) {
        DemandParticipant participant = participantMapper.selectByDemandAndUser(demandId, userId);
        return participant != null && participant.getStatus() != DemandParticipant.STATUS_CANCELLED;
    }

    @Override
    @Transactional
    public DemandParticipant joinDemand(Integer demandId, Integer userId, String remark) {
        ShareDemand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new RuntimeException("需求不存在");
        }
        
        if (demand.getStatus() != ShareDemand.STATUS_SEARCHING) {
            throw new RuntimeException("该需求已结束招募");
        }
        
        if (!creditService.isUserEligibleForMatching(userId)) {
            throw new RuntimeException("信用分不足，无法加入拼房");
        }
        
        DemandParticipant existing = participantMapper.selectByDemandAndUser(demandId, userId);
        if (existing != null) {
            if (existing.getStatus() == DemandParticipant.STATUS_CANCELLED) {
                existing.setStatus(DemandParticipant.STATUS_PENDING);
                existing.setRemark(remark);
                existing.setJoinTime(new Date());
                updateById(existing);
                updateParticipantCount(demandId);
                checkAndMatch(demandId);
                return existing;
            }
            throw new RuntimeException("您已经加入过该需求");
        }
        
        int currentPeople = demand.getCurrentPeople() != null ? demand.getCurrentPeople() : 0;
        int maxPeople = demand.getMaxPeople() != null ? demand.getMaxPeople() : 2;
        
        if (currentPeople >= maxPeople) {
            throw new RuntimeException("该需求已满员");
        }
        
        DemandParticipant participant = new DemandParticipant();
        participant.setDemandId(demandId);
        participant.setUserId(userId);
        participant.setRemark(remark);
        participant.setStatus(DemandParticipant.STATUS_PENDING);
        participant.setJoinTime(new Date());
        
        save(participant);
        
        updateParticipantCount(demandId);
        
        checkAndMatch(demandId);
        
        logger.info("用户 {} 加入需求 {}", userId, demandId);
        
        return participant;
    }

    @Override
    @Transactional
    public boolean leaveDemand(Integer demandId, Integer userId) {
        DemandParticipant participant = participantMapper.selectByDemandAndUser(demandId, userId);
        if (participant == null) {
            return false;
        }
        
        ShareDemand demand = demandMapper.selectById(demandId);
        if (demand != null && demand.getUserId().equals(userId)) {
            throw new RuntimeException("发起人不能退出自己的需求");
        }
        
        participant.setStatus(DemandParticipant.STATUS_CANCELLED);
        updateById(participant);
        
        updateParticipantCount(demandId);
        
        if (demand != null && demand.getStatus() == ShareDemand.STATUS_MATCHED) {
            demand.setStatus(ShareDemand.STATUS_SEARCHING);
            demandMapper.updateById(demand);
        }
        
        logger.info("用户 {} 退出需求 {}", userId, demandId);
        
        return true;
    }

    @Override
    public List<ShareDemand> getJoinedDemands(Integer userId) {
        logger.info("[排查日志-读取Service] 用户 {} 开始查询已加入的需求", userId);
        
        if (userId == null) {
            logger.error("[排查日志-读取Service] userId为null，无法查询");
            return java.util.Collections.emptyList();
        }
        
        List<DemandParticipant> participants = participantMapper.selectByUserId(userId);
        logger.info("[排查日志-读取Service] 用户 {} 的参与者记录数: {}", userId, participants != null ? participants.size() : 0);
        
        if (participants == null || participants.isEmpty()) {
            logger.warn("[排查日志-读取Service] 用户 {} 在DemandParticipant表中没有记录", userId);
            return java.util.Collections.emptyList();
        }
        
        for (DemandParticipant p : participants) {
            logger.info("[排查日志-读取Service] 参与者记录: participantId={}, demandId={}, userId={}, status={}", 
                p.getParticipantId(), p.getDemandId(), p.getUserId(), p.getStatus());
        }
        
        List<ShareDemand> demands = participants.stream()
                .map(p -> {
                    ShareDemand d = demandMapper.selectDetailById(p.getDemandId());
                    if (d != null) {
                        logger.info("[排查日志-读取Service] participantId={}, demandId={}, 查到的status={}", 
                            p.getParticipantId(), p.getDemandId(), d.getStatus());
                    } else {
                        logger.warn("[排查日志-读取Service] participantId={}, demandId={} 查询需求返回null", 
                            p.getParticipantId(), p.getDemandId());
                    }
                    return d;
                })
                .filter(d -> d != null)
                .toList();
        
        logger.info("[排查日志-读取Service] 用户 {} 最终返回的需求数: {}", userId, demands.size());
        return demands;
    }

    @Override
    public void updateParticipantCount(Integer demandId) {
        int count = participantMapper.countByDemandId(demandId);
        ShareDemand demand = demandMapper.selectById(demandId);
        if (demand != null) {
            demand.setCurrentPeople(count);
            demandMapper.updateById(demand);
        }
    }
    
    private void checkAndMatch(Integer demandId) {
        ShareDemand demand = demandMapper.selectDetailById(demandId);
        if (demand == null) {
            logger.warn("[排查日志-写入] demandId={} 查询需求详情返回null", demandId);
            return;
        }
        
        int currentPeople = participantMapper.countByDemandId(demandId);
        int minPeople = demand.getMinPeople() != null ? demand.getMinPeople() : 2;
        
        logger.info("[排查日志-写入] demandId={}, 当前人数={}, 最小匹配人数={}, 当前需求状态={}", 
            demandId, currentPeople, minPeople, demand.getStatus());
        
        if (currentPeople >= minPeople) {
            ShareDemand demandToUpdate = demandMapper.selectById(demandId);
            logger.info("[排查日志-写入] 更新前: demandId={}, status={}", demandId, demandToUpdate.getStatus());
            
            demandToUpdate.setStatus(ShareDemand.STATUS_MATCHED);
            demandMapper.updateById(demandToUpdate);
            
            logger.info("[排查日志-写入] 更新后: demandId={}, status={}, STATUS_MATCHED常量值={}", 
                demandId, demandToUpdate.getStatus(), ShareDemand.STATUS_MATCHED);
            
            LambdaQueryWrapper<DemandParticipant> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DemandParticipant::getDemandId, demandId)
                   .ne(DemandParticipant::getStatus, DemandParticipant.STATUS_CANCELLED);
            
            List<DemandParticipant> participants = list(wrapper);
            for (DemandParticipant p : participants) {
                p.setStatus(DemandParticipant.STATUS_CONFIRMED);
                updateById(p);
            }
            
            sendMatchNotifications(demand, participants);
            
            logger.info("需求 {} 已满员，自动匹配成功，共 {} 人", demandId, currentPeople);
        } else {
            logger.info("[排查日志-写入] demandId={} 未达到匹配条件，不更新状态", demandId);
        }
    }
    
    private void sendMatchNotifications(ShareDemand demand, List<DemandParticipant> participants) {
        String hotelName = demand.getHotelName() != null ? demand.getHotelName() : "酒店";
        String checkInDate = demand.getCheckInDate() != null ? 
            new java.text.SimpleDateFormat("yyyy-MM-dd").format(demand.getCheckInDate()) : "";
        String checkOutDate = demand.getCheckOutDate() != null ? 
            new java.text.SimpleDateFormat("yyyy-MM-dd").format(demand.getCheckOutDate()) : "";
        
        String title = "🎉 拼房匹配成功";
        String content = String.format("您参与的拼房需求已匹配成功！酒店：%s，入住日期：%s - %s，拼房人数：%d人。请按时入住。", 
            hotelName, checkInDate, checkOutDate, participants.size());
        
        for (DemandParticipant p : participants) {
            try {
                notificationService.sendNotification(
                    p.getUserId(),
                    Notification.TYPE_MATCH,
                    title,
                    content,
                    demand.getDemandId()
                );
            } catch (Exception e) {
                logger.error("发送匹配通知失败，用户ID: {}", p.getUserId(), e);
            }
        }
    }
}
