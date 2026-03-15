package com.hotelshare.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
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
        
        Page<ShareDemand> page = new Page<>(current, size);
        page.addOrder(OrderItem.desc("d.create_time"));
        IPage<ShareDemand> result = demandMapper.selectDemandsWithDetail(
                page, hotelId, checkInDate, checkOutDate, genderRequirement);
        
        return new PageResult<>(result.getTotal(), current, size, result.getRecords());
    }
    
    @Override
    public PageResult<ShareDemand> getDemandPool(Long current, Long size, String keyword, 
            Integer genderRequirement, LocalDate startDate, LocalDate endDate) {
        Page<ShareDemand> page = new Page<>(current, size);
        page.addOrder(OrderItem.desc("d.create_time"));
        IPage<ShareDemand> result = demandMapper.selectDemandPool(
                page, keyword, genderRequirement, startDate, endDate);
        return new PageResult<>(result.getTotal(), current, size, result.getRecords());
    }
    
    @Override
    public ShareDemand getDemandDetailWithFullInfo(Integer demandId) {
        return demandMapper.selectDemandDetailById(demandId);
    }
    
    @Override
    public PageResult<ShareDemand> smartMatch(String city, BigDecimal budget, String tags, 
            Long current, Long size) {
        
        LambdaQueryWrapper<ShareDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareDemand::getStatus, ShareDemand.STATUS_SEARCHING);
        
        List<ShareDemand> allDemands = list(wrapper);
        
        for (ShareDemand demand : allDemands) {
            Hotel hotel = hotelService.getById(demand.getHotelId());
            if (hotel != null) {
                demand.setCity(hotel.getCity());
                demand.setHotelName(hotel.getHotelName());
            }
        }
        
        List<String> userTags = parseTags(tags);
        
        for (ShareDemand demand : allDemands) {
            int score = calculateMatchScore(demand, city, budget, userTags);
            demand.setMatchScore(score);
        }
        
        allDemands.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));
        
        long total = allDemands.size();
        int fromIndex = (int) ((current - 1) * size);
        int toIndex = (int) Math.min(fromIndex + size, total);
        
        List<ShareDemand> pagedList;
        if (fromIndex >= total) {
            pagedList = new ArrayList<>();
        } else {
            pagedList = allDemands.subList(fromIndex, toIndex);
        }
        
        return new PageResult<>(total, current, size, pagedList);
    }
    
    private int calculateMatchScore(ShareDemand demand, String city, BigDecimal budget, List<String> userTags) {
        int score = 0;
        
        if (city != null && !city.isEmpty() && city.equals(demand.getCity())) {
            score += 40;
        }
        
        if (budget != null && demand.getMaxBudget() != null) {
            BigDecimal demandBudget = demand.getMaxBudget();
            BigDecimal maxBudget = budget.max(demandBudget);
            BigDecimal diff = budget.subtract(demandBudget).abs();
            
            if (maxBudget.compareTo(BigDecimal.ZERO) > 0) {
                double ratio = 1.0 - diff.divide(maxBudget, 4, RoundingMode.HALF_UP).doubleValue();
                ratio = Math.max(0, ratio);
                score += (int) (30 * ratio);
            }
        }
        
        if (userTags != null && !userTags.isEmpty()) {
            List<String> demandTags = parseTags(demand.getRemark());
            if (!demandTags.isEmpty()) {
                Set<String> userTagSet = new HashSet<>(userTags);
                Set<String> demandTagSet = new HashSet<>(demandTags);
                userTagSet.retainAll(demandTagSet);
                
                int intersectionCount = userTagSet.size();
                double tagScore = (double) intersectionCount / userTags.size() * 30;
                score += (int) tagScore;
            }
        }
        
        return Math.min(100, Math.max(0, score));
    }
    
    private List<String> parseTags(String tags) {
        if (tags == null || tags.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(tags.split("[,，、\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
