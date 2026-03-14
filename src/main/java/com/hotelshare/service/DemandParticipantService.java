package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.DemandParticipant;
import com.hotelshare.entity.ShareDemand;

import java.util.List;

public interface DemandParticipantService extends IService<DemandParticipant> {
    
    List<DemandParticipant> getParticipantsByDemandId(Integer demandId);
    
    int getParticipantCount(Integer demandId);
    
    boolean hasJoined(Integer demandId, Integer userId);
    
    DemandParticipant joinDemand(Integer demandId, Integer userId, String remark);
    
    boolean leaveDemand(Integer demandId, Integer userId);
    
    List<ShareDemand> getJoinedDemands(Integer userId);
    
    void updateParticipantCount(Integer demandId);
}
