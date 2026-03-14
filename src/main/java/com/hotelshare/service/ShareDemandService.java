package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.dto.ShareDemandCreateDTO;
import com.hotelshare.entity.ShareDemand;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface ShareDemandService extends IService<ShareDemand> {
    
    ShareDemand createDemand(ShareDemandCreateDTO dto, Integer userId);
    
    ShareDemand getDemandDetail(Integer demandId);
    
    List<ShareDemand> getUserDemands(Integer userId);
    
    List<ShareDemand> getSearchingDemands();
    
    List<ShareDemand> findMatchingDemands(Integer hotelId, Date checkInDate, Date checkOutDate, Integer excludeUserId);
    
    boolean updateStatus(Integer demandId, Integer status);
    
    boolean closeDemand(Integer demandId, Integer userId);
    
    PageResult<ShareDemand> searchDemands(Long current, Long size, Integer hotelId, 
            LocalDate checkInDate, LocalDate checkOutDate, Integer genderRequirement);
    
    /**
     * 获取需求池列表（只返回状态为寻找中的需求）
     */
    PageResult<ShareDemand> getDemandPool(Long current, Long size, String keyword, 
            Integer genderRequirement, LocalDate startDate, LocalDate endDate);
    
    /**
     * 获取需求详情（包含完整信息）
     */
    ShareDemand getDemandDetailWithFullInfo(Integer demandId);
}
