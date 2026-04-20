package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.common.PageResult;
import com.hotelshare.dto.ShareDemandCreateDTO;
import com.hotelshare.entity.ShareDemand;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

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
    
    PageResult<ShareDemand> getDemandPool(Long current, Long size, String keyword, 
            Integer genderRequirement, LocalDate startDate, LocalDate endDate);
    
    ShareDemand getDemandDetailWithFullInfo(Integer demandId);
    
    List<Map<String, Object>> smartMatch(Integer userId, String city, LocalDate checkInDate, 
            LocalDate checkOutDate, Integer genderRequirement);
}
