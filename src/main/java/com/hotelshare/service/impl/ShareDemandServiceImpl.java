package com.hotelshare.service.impl;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotelshare.common.PageResult;
import com.hotelshare.dto.ShareDemandCreateDTO;
import com.hotelshare.entity.DemandParticipant;
import com.hotelshare.entity.Hotel;
import com.hotelshare.entity.Room;
import com.hotelshare.entity.ShareDemand;
import com.hotelshare.mapper.ShareDemandMapper;
import com.hotelshare.service.CreditService;
import com.hotelshare.service.DemandParticipantService;
import com.hotelshare.service.HotelService;
import com.hotelshare.service.RoomService;
import com.hotelshare.service.ShareDemandService;
import com.hotelshare.service.SharePostService;

@Service
public class ShareDemandServiceImpl extends ServiceImpl<ShareDemandMapper, ShareDemand> implements ShareDemandService {
    
    private static final Logger logger = LoggerFactory.getLogger(ShareDemandServiceImpl.class);
    
    @Autowired
    private ShareDemandMapper demandMapper;
    
    @Autowired
    private SharePostService postService;
    
    @Autowired
    private HotelService hotelService;
    
    @Autowired
    private RoomService roomService;
    
    @Autowired
    private CreditService creditService;
    
    @Autowired
    private DemandParticipantService participantService;

    @Override
    @Transactional
    public ShareDemand createDemand(ShareDemandCreateDTO dto, Integer userId) {
        if (!creditService.isUserEligibleForMatching(userId)) {
            throw new RuntimeException("信用分不足，无法发布拼房需求");
        }
        
        ShareDemand demand = new ShareDemand();
        demand.setUserId(userId);
        demand.setHotelId(dto.getHotelId());
        demand.setRoomId(dto.getRoomId());
        demand.setCheckInDate(java.sql.Date.valueOf(dto.getCheckInDate()));
        demand.setCheckOutDate(java.sql.Date.valueOf(dto.getCheckOutDate()));
        demand.setMaxBudget(dto.getMaxBudget());
        demand.setGenderRequirement(dto.getGenderRequirement() != null ? dto.getGenderRequirement() : 0);
        demand.setRemark(dto.getRemark());
        demand.setMinPeople(dto.getMinPeople() != null ? dto.getMinPeople() : 2);
        demand.setMaxPeople(dto.getMaxPeople() != null ? dto.getMaxPeople() : 2);
        demand.setCurrentPeople(0);
        demand.setStatus(ShareDemand.STATUS_SEARCHING);
        
        save(demand);
        
        DemandParticipant participant = new DemandParticipant();
        participant.setDemandId(demand.getDemandId());
        participant.setUserId(userId);
        participant.setRemark("发起人");
        participant.setStatus(DemandParticipant.STATUS_CONFIRMED);
        participant.setJoinTime(new java.util.Date());
        participantService.save(participant);
        
        participantService.updateParticipantCount(demand.getDemandId());
        
        String title = generatePostTitle(demand);
        String content = dto.getContent() != null ? dto.getContent() : generateDefaultContent(demand);
        
        postService.createPost(demand.getDemandId(), userId, title, content, dto.getImages());
        
        logger.info("创建拼房需求成功: demandId={}, userId={}", demand.getDemandId(), userId);
        
        return demand;
    }
    
    private String generatePostTitle(ShareDemand demand) {
        Hotel hotel = hotelService.getById(demand.getHotelId());
        String hotelName = hotel != null ? hotel.getHotelName() : "酒店";
        return "【拼房】" + hotelName + " " + demand.getCheckInDate() + " ~ " + demand.getCheckOutDate();
    }
    
    private String generateDefaultContent(ShareDemand demand) {
        Hotel hotel = hotelService.getById(demand.getHotelId());
        Room room = demand.getRoomId() != null ? roomService.getById(demand.getRoomId()) : null;
        
        StringBuilder sb = new StringBuilder();
        sb.append("寻找拼房伙伴！\n\n");
        sb.append("酒店：").append(hotel != null ? hotel.getHotelName() : "待定").append("\n");
        if (room != null) {
            sb.append("房型：").append(room.getRoomType()).append("\n");
        }
        sb.append("入住日期：").append(demand.getCheckInDate()).append("\n");
        sb.append("退房日期：").append(demand.getCheckOutDate()).append("\n");
        sb.append("性别要求：").append(demand.getGenderRequirementText()).append("\n");
        if (demand.getMaxBudget() != null) {
            sb.append("预算上限：¥").append(demand.getMaxBudget()).append("\n");
        }
        if (demand.getRemark() != null && !demand.getRemark().isEmpty()) {
            sb.append("\n备注：").append(demand.getRemark());
        }
        
        return sb.toString();
    }

    @Override
    public ShareDemand getDemandDetail(Integer demandId) {
        return demandMapper.selectDetailById(demandId);
    }

    @Override
    public List<ShareDemand> getUserDemands(Integer userId) {
        return demandMapper.selectByUserId(userId);
    }

    @Override
    public List<ShareDemand> getSearchingDemands() {
        return demandMapper.selectByStatus(ShareDemand.STATUS_SEARCHING);
    }

    @Override
    public List<ShareDemand> findMatchingDemands(Integer hotelId, Date checkInDate, Date checkOutDate, Integer excludeUserId) {
        return demandMapper.findMatchingDemands(hotelId, checkInDate, checkOutDate, excludeUserId);
    }

    @Override
    @Transactional
    public boolean updateStatus(Integer demandId, Integer status) {
        ShareDemand demand = getById(demandId);
        if (demand == null) {
            return false;
        }
        demand.setStatus(status);
        return updateById(demand);
    }

    @Override
    @Transactional
    public boolean closeDemand(Integer demandId, Integer userId) {
        ShareDemand demand = getById(demandId);
        if (demand == null || !demand.getUserId().equals(userId)) {
            return false;
        }
        demand.setStatus(ShareDemand.STATUS_CLOSED);
        return updateById(demand);
    }

    @Override
    public PageResult<ShareDemand> searchDemands(Long current, Long size, Integer hotelId, 
            LocalDate checkInDate, LocalDate checkOutDate, Integer genderRequirement) {
        
        IPage<ShareDemand> page = demandMapper.selectDemandsWithDetail(
                new Page<>(current, size), hotelId, checkInDate, checkOutDate, genderRequirement);
        
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }
    
    @Override
    public PageResult<ShareDemand> getDemandPool(Long current, Long size, String keyword, 
            Integer genderRequirement, LocalDate startDate, LocalDate endDate) {
        IPage<ShareDemand> page = demandMapper.selectDemandPool(
                new Page<>(current, size), keyword, genderRequirement, startDate, endDate);
        return new PageResult<>(page.getTotal(), current, size, page.getRecords());
    }
    
    @Override
    public ShareDemand getDemandDetailWithFullInfo(Integer demandId) {
        return demandMapper.selectDemandDetailById(demandId);
    }
}
