package com.hotelshare.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import com.hotelshare.entity.InterestTag;
import com.hotelshare.entity.Room;
import com.hotelshare.entity.ShareDemand;
import com.hotelshare.entity.User;
import com.hotelshare.entity.UserTag;
import com.hotelshare.mapper.ShareDemandMapper;
import com.hotelshare.service.CreditService;
import com.hotelshare.service.DemandParticipantService;
import com.hotelshare.service.HotelService;
import com.hotelshare.service.InterestTagService;
import com.hotelshare.service.RoomService;
import com.hotelshare.service.ShareDemandService;
import com.hotelshare.service.SharePostService;
import com.hotelshare.service.UserService;
import com.hotelshare.service.UserTagService;

/**
 * 拼房需求服务实现类
 * 
 * 本服务实现了基于多维向量余弦相似度与文本相似度的混合推荐算法，
 * 用于智能匹配具有相似拼房需求的用户。
 * 
 * 算法核心思想：
 * 1. 硬性过滤：基于时间、城市、性别等约束条件进行初步筛选
 * 2. 向量化计算：将用户的多维数值特征构建为特征向量，计算余弦相似度
 * 3. 文本特征匹配：基于用户简介和需求备注的文本相似度计算
 * 4. 综合加权：融合数值相似度与文本相似度，得到最终匹配分数
 * 
 * @author 毕业设计
 * @version 2.0
 */
@Service
public class ShareDemandServiceImpl extends ServiceImpl<ShareDemandMapper, ShareDemand> implements ShareDemandService {
    
    private static final Logger logger = LoggerFactory.getLogger(ShareDemandServiceImpl.class);
    
    /**
     * 日期灵活度（天数）：允许入住日期前后浮动的天数范围
     */
    private static final int DATE_FLEXIBILITY_DAYS = 3;
    
    /**
     * 位置匹配奖励系数
     */
    private static final double SAME_CITY_BONUS = 1.2;
    private static final double SAME_HOTEL_BONUS = 1.5;
    
    /**
     * 向量相似度权重：余弦相似度在最终评分中的占比（70%）
     */
    private static final double VECTOR_SIMILARITY_WEIGHT = 0.7;
    
    /**
     * 文本相似度权重：文本相似度在最终评分中的占比（30%）
     */
    private static final double TEXT_SIMILARITY_WEIGHT = 0.3;
    
    /**
     * 特征向量维度定义
     * 向量结构：[预算归一化值, 信用分归一化值, 年龄归一化值, 性别匹配度, 日期匹配度]
     */
    private static final int VECTOR_DIMENSION = 5;
    private static final int INDEX_BUDGET = 0;
    private static final int INDEX_CREDIT = 1;
    private static final int INDEX_AGE = 2;
    private static final int INDEX_GENDER = 3;
    private static final int INDEX_DATE = 4;
    
    /**
     * 预算归一化参数：假设预算范围为0-5000元
     */
    private static final double MAX_BUDGET = 5000.0;
    
    /**
     * 年龄归一化参数：假设年龄范围为18-80岁
     */
    private static final double MIN_AGE = 18.0;
    private static final double MAX_AGE = 80.0;
    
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
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserTagService userTagService;
    
    @Autowired
    private InterestTagService interestTagService;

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
    public List<Map<String, Object>> smartMatch(Integer userId, String city, LocalDate checkInDate, 
            LocalDate checkOutDate, Integer genderRequirement) {
        
        logger.info("智能匹配开始 - userId: {}, city: {}, checkIn: {}, checkOut: {}, gender: {}", 
                userId, city, checkInDate, checkOutDate, genderRequirement);
        
        User currentUser = userService.getById(userId);
        if (currentUser == null) {
            logger.warn("用户不存在: {}", userId);
            return new ArrayList<>();
        }
        
        List<UserTag> currentUserTags = userTagService.getTagsByUserId(userId);
        Set<Integer> currentTagIds = currentUserTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());
        
        List<ShareDemand> candidates = findMatchCandidates(userId, city, checkInDate, checkOutDate, genderRequirement);
        logger.info("找到 {} 个候选需求", candidates.size());
        
        List<MatchResult> scoredMatches = new ArrayList<>();
        
        for (ShareDemand candidate : candidates) {
            MatchResult result = calculateMatchScore(candidate, currentUser, currentTagIds, 
                    city, checkInDate, checkOutDate, genderRequirement);
            if (result != null && result.matchScore >= 20) {
                scoredMatches.add(result);
            }
        }
        
        scoredMatches.sort((a, b) -> Double.compare(b.matchScore, a.matchScore));
        
        return scoredMatches.stream()
                .limit(10)
                .map(this::toMatchMap)
                .collect(Collectors.toList());
    }
    
    private List<ShareDemand> findMatchCandidates(Integer userId, String city, 
            LocalDate checkInDate, LocalDate checkOutDate, Integer genderRequirement) {
        
        LocalDate startDate = checkInDate.minusDays(DATE_FLEXIBILITY_DAYS);
        LocalDate endDate = checkOutDate.plusDays(DATE_FLEXIBILITY_DAYS);
        
        LambdaQueryWrapper<ShareDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareDemand::getStatus, ShareDemand.STATUS_SEARCHING)
                .ne(ShareDemand::getUserId, userId)
                .ge(ShareDemand::getCheckInDate, java.sql.Date.valueOf(startDate))
                .le(ShareDemand::getCheckOutDate, java.sql.Date.valueOf(endDate));
        
        if (genderRequirement != null && genderRequirement > 0) {
            wrapper.and(w -> w.eq(ShareDemand::getGenderRequirement, 0)
                    .or().eq(ShareDemand::getGenderRequirement, genderRequirement));
        }
        
        List<ShareDemand> demands = list(wrapper);
        
        if (city != null && !city.isEmpty()) {
            List<Hotel> cityHotels = hotelService.getHotelsByCity(city);
            Set<Integer> cityHotelIds = cityHotels.stream()
                    .map(Hotel::getHotelId)
                    .collect(Collectors.toSet());
            
            return demands.stream()
                    .filter(d -> d.getHotelId() != null && cityHotelIds.contains(d.getHotelId()))
                    .collect(Collectors.toList());
        }
        
        return demands;
    }
    
    private MatchResult calculateMatchScore(ShareDemand demand, User currentUser, Set<Integer> currentTagIds,
            String targetCity, LocalDate targetCheckIn, LocalDate targetCheckOut, Integer targetGender) {
        
        User demandUser = userService.getById(demand.getUserId());
        if (demandUser == null) {
            return null;
        }
        
        if (!matchesGenderRequirement(demand, currentUser)) {
            return null;
        }
        
        MatchResult result = new MatchResult();
        result.demand = demand;
        result.user = demandUser;
        
        double locationScore = calculateLocationScore(demand, targetCity);
        result.locationScore = locationScore;
        
        double dateScore = calculateDateScore(demand, targetCheckIn, targetCheckOut);
        
        double[] currentVector = buildFeatureVector(
                currentUser.getCreditScore(),
                currentUser.getAge(),
                currentUser.getGender(),
                demand.getGenderRequirement(),
                demand.getMaxBudget(),
                dateScore
        );
        
        double[] candidateVector = buildFeatureVector(
                demandUser.getCreditScore(),
                demandUser.getAge(),
                demandUser.getGender(),
                demand.getGenderRequirement(),
                demand.getMaxBudget(),
                dateScore
        );
        
        double cosineSimilarity = calculateCosineSimilarity(currentVector, candidateVector);
        result.cosineSimilarity = cosineSimilarity;
        
        String currentText = buildTextFeature(currentUser.getBio(), null);
        String candidateText = buildTextFeature(demandUser.getBio(), demand.getRemark());
        double textSimilarity = calculateTextSimilarity(currentText, candidateText);
        result.textSimilarity = textSimilarity;
        
        double vectorScore = cosineSimilarity * 100;
        double textScore = textSimilarity * 100;
        
        double hybridScore = vectorScore * VECTOR_SIMILARITY_WEIGHT + textScore * TEXT_SIMILARITY_WEIGHT;
        
        hybridScore *= locationScore;
        
        result.matchScore = hybridScore;
        result.vectorScore = vectorScore;
        result.textScore = textScore;
        result.dateScore = dateScore;
        result.creditScore = demandUser.getCreditScore() != null ? demandUser.getCreditScore() : 80;
        
        result.commonTags = getCommonTagNames(currentTagIds, demand.getUserId());
        
        logger.debug("匹配计算 - 用户: {}, 余弦相似度: {:.4f}, 文本相似度: {:.4f}, 综合分数: {:.2f}",
                demandUser.getUsername(), cosineSimilarity, textSimilarity, hybridScore);
        
        return result;
    }
    
    /**
     * 构建多维特征向量
     * 
     * 该方法将用户的数值型特征转换为标准化的多维向量表示。
     * 向量维度说明：
     * - 维度0：预算归一化值（0-1范围）
     * - 维度1：信用分归一化值（0-1范围）
     * - 维度2：年龄归一化值（0-1范围）
     * - 维度3：性别匹配度（0或1）
     * - 维度4：日期匹配度（0-1范围）
     * 
     * 归一化处理确保各维度特征具有相同的量级，
     * 避免某一特征因数值范围过大而主导相似度计算。
     * 
     * @param creditScore 用户信用分
     * @param age 用户年龄
     * @param gender 用户性别
     * @param genderRequirement 性别要求
     * @param budget 预算金额
     * @param dateScore 日期匹配分数
     * @return 归一化后的特征向量
     */
    private double[] buildFeatureVector(Integer creditScore, Integer age, Character gender,
                                        Integer genderRequirement, BigDecimal budget, double dateScore) {
        double[] vector = new double[VECTOR_DIMENSION];
        
        double normalizedBudget = 0.5;
        if (budget != null) {
            normalizedBudget = Math.min(budget.doubleValue() / MAX_BUDGET, 1.0);
        }
        vector[INDEX_BUDGET] = normalizedBudget;
        
        double normalizedCredit = 0.8;
        if (creditScore != null) {
            normalizedCredit = Math.min(creditScore / 100.0, 1.0);
        }
        vector[INDEX_CREDIT] = normalizedCredit;
        
        double normalizedAge = 0.5;
        if (age != null) {
            normalizedAge = (age - MIN_AGE) / (MAX_AGE - MIN_AGE);
            normalizedAge = Math.max(0, Math.min(1, normalizedAge));
        }
        vector[INDEX_AGE] = normalizedAge;
        
        double genderMatch = 1.0;
        if (genderRequirement != null && genderRequirement > 0 && gender != null) {
            boolean matches = (genderRequirement == 1 && gender == 'M') ||
                             (genderRequirement == 2 && gender == 'F');
            genderMatch = matches ? 1.0 : 0.0;
        }
        vector[INDEX_GENDER] = genderMatch;
        
        vector[INDEX_DATE] = dateScore;
        
        return vector;
    }
    
    /**
     * 计算余弦相似度
     * 
     * 余弦相似度是衡量两个向量在多维空间中方向相似程度的指标。
     * 其取值范围为[-1, 1]，值越接近1表示两个向量方向越相似。
     * 
     * 数学公式：
     * cos(θ) = (A · B) / (||A|| × ||B||)
     * 
     * 其中：
     * - A · B 表示向量A与向量B的点积
     * - ||A|| 表示向量A的欧几里得范数（模长）
     * 
     * 在推荐系统中的应用：
     * 余弦相似度能够有效衡量用户特征向量之间的相似性，
     * 而不受向量长度（用户活跃度等）的影响，具有较好的鲁棒性。
     * 
     * @param vectorA 向量A
     * @param vectorB 向量B
     * @return 余弦相似度值，范围[0, 1]
     */
    private double calculateCosineSimilarity(double[] vectorA, double[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("向量维度必须相同");
        }
        
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }
        
        if (normA == 0 || normB == 0) {
            return 0.0;
        }
        
        double cosineSimilarity = dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
        
        return Math.max(0, Math.min(1, cosineSimilarity));
    }
    
    /**
     * 构建文本特征
     * 
     * 将用户的个人简介(bio)和需求备注(remark)合并为统一的文本特征，
     * 用于后续的文本相似度计算。
     * 
     * @param bio 用户个人简介
     * @param remark 拼房需求备注
     * @return 合并后的文本特征
     */
    private String buildTextFeature(String bio, String remark) {
        StringBuilder sb = new StringBuilder();
        if (bio != null && !bio.trim().isEmpty()) {
            sb.append(bio.trim()).append(" ");
        }
        if (remark != null && !remark.trim().isEmpty()) {
            sb.append(remark.trim());
        }
        return sb.toString().trim();
    }
    
    /**
     * 计算文本相似度（基于Jaccard相似度）
     * 
     * Jaccard相似度是一种衡量两个集合相似程度的指标，
     * 定义为两个集合交集大小与并集大小的比值。
     * 
     * 数学公式：
     * J(A, B) = |A ∩ B| / |A ∪ B|
     * 
     * 在文本相似度计算中的应用：
     * 1. 文本预处理：去除标点符号、转换为小写
     * 2. 分词：将文本切分为词语集合
     * 3. 计算词语集合的Jaccard相似度
     * 
     * 该方法能够有效捕捉用户简介和需求描述中的关键词重合度，
     * 反映用户在性格特点、生活习惯、拼房偏好等方面的相似性。
     * 
     * @param textA 文本A
     * @param textB 文本B
     * @return Jaccard相似度值，范围[0, 1]
     */
    private double calculateTextSimilarity(String textA, String textB) {
        if (textA == null || textA.isEmpty() || textB == null || textB.isEmpty()) {
            return 0.0;
        }
        
        Set<String> wordsA = tokenize(textA);
        Set<String> wordsB = tokenize(textB);
        
        if (wordsA.isEmpty() && wordsB.isEmpty()) {
            return 1.0;
        }
        if (wordsA.isEmpty() || wordsB.isEmpty()) {
            return 0.0;
        }
        
        Set<String> intersection = new HashSet<>(wordsA);
        intersection.retainAll(wordsB);
        
        Set<String> union = new HashSet<>(wordsA);
        union.addAll(wordsB);
        
        return (double) intersection.size() / union.size();
    }
    
    /**
     * 文本分词方法
     * 
     * 将输入文本切分为词语集合，用于Jaccard相似度计算。
     * 处理步骤：
     * 1. 去除标点符号和特殊字符
     * 2. 转换为小写
     * 3. 按空格和常见中文分词进行切分
     * 
     * @param text 输入文本
     * @return 词语集合
     */
    private Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        
        String cleaned = text.replaceAll("[\\p{Punct}\\p{Punctuation}]", " ");
        cleaned = cleaned.toLowerCase();
        
        String[] words = cleaned.split("\\s+");
        for (String word : words) {
            if (word.length() > 1) {
                tokens.add(word);
            }
        }
        
        for (int i = 0; i < cleaned.length() - 1; i++) {
            String bigram = cleaned.substring(i, i + 2).trim();
            if (bigram.length() == 2 && !bigram.contains(" ")) {
                tokens.add(bigram);
            }
        }
        
        return tokens;
    }
    
    private boolean matchesGenderRequirement(ShareDemand demand, User user) {
        Integer requirement = demand.getGenderRequirement();
        if (requirement == null || requirement == 0) {
            return true;
        }
        
        Character userGender = user.getGender();
        char genderChar = userGender != null ? userGender : ' ';
        
        return !((requirement == 1 && genderChar != 'M') ||
                 (requirement == 2 && genderChar != 'F'));
    }
    
    private double calculateLocationScore(ShareDemand demand, String targetCity) {
        Hotel hotel = hotelService.getById(demand.getHotelId());
        if (hotel == null) {
            return 0.5;
        }
        
        if (targetCity != null && !targetCity.isEmpty() && targetCity.equals(hotel.getCity())) {
            return SAME_CITY_BONUS;
        }
        
        return 0.8;
    }
    
    private double calculateDateScore(ShareDemand demand, LocalDate targetCheckIn, LocalDate targetCheckOut) {
        LocalDate demandCheckIn = demand.getCheckInDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate demandCheckOut = demand.getCheckOutDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        
        long checkInDiff = Math.abs(ChronoUnit.DAYS.between(targetCheckIn, demandCheckIn));
        long checkOutDiff = Math.abs(ChronoUnit.DAYS.between(targetCheckOut, demandCheckOut));
        
        double maxDiff = Math.max(checkInDiff, checkOutDiff);
        
        if (maxDiff == 0) {
            return 1.0;
        } else if (maxDiff <= DATE_FLEXIBILITY_DAYS) {
            return 1.0 - (maxDiff / (DATE_FLEXIBILITY_DAYS * 2.0));
        }
        return 0.5;
    }
    
    private double calculateTagSimilarity(Set<Integer> currentTagIds, Integer candidateUserId) {
        List<UserTag> candidateTags = userTagService.getTagsByUserId(candidateUserId);
        Set<Integer> candidateTagIds = candidateTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());
        
        if (currentTagIds.isEmpty() && candidateTagIds.isEmpty()) {
            return 0.5;
        }
        if (currentTagIds.isEmpty() || candidateTagIds.isEmpty()) {
            return 0.3;
        }
        
        Set<Integer> intersection = new HashSet<>(currentTagIds);
        intersection.retainAll(candidateTagIds);
        
        Set<Integer> union = new HashSet<>(currentTagIds);
        union.addAll(candidateTagIds);
        
        return (double) intersection.size() / union.size();
    }
    
    private double calculateCreditScore(User user) {
        Integer credit = user.getCreditScore();
        if (credit == null) {
            credit = CreditService.DEFAULT_CREDIT;
        }
        return Math.min(credit / 100.0, 1.0);
    }
    
    private double calculateAgeScore(Integer age1, Integer age2) {
        if (age1 == null || age2 == null) {
            return 0.5;
        }
        
        int diff = Math.abs(age1 - age2);
        if (diff <= 3) {
            return 1.0;
        } else if (diff <= 5) {
            return 0.8;
        } else if (diff <= 10) {
            return 0.5;
        }
        return 0.2;
    }
    
    private List<String> getCommonTagNames(Set<Integer> tagIds1, Integer candidateUserId) {
        List<UserTag> candidateTags = userTagService.getTagsByUserId(candidateUserId);
        Set<Integer> candidateTagIds = candidateTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());
        
        Set<Integer> common = new HashSet<>(tagIds1);
        common.retainAll(candidateTagIds);
        
        return common.stream()
                .map(tagId -> {
                    InterestTag tag = interestTagService.getById(tagId);
                    return tag != null ? tag.getTagName() : "";
                })
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toList());
    }
    
    private Map<String, Object> toMatchMap(MatchResult result) {
        Map<String, Object> map = new HashMap<>();
        ShareDemand demand = result.demand;
        User user = result.user;
        Hotel hotel = demand.getHotelId() != null ? hotelService.getById(demand.getHotelId()) : null;
        Room room = demand.getRoomId() != null ? roomService.getById(demand.getRoomId()) : null;
        
        map.put("demandId", demand.getDemandId());
        map.put("matchScore", Math.round(result.matchScore * 10) / 10.0);
        map.put("locationScore", Math.round(result.locationScore * 10) / 10.0);
        map.put("dateScore", Math.round(result.dateScore * 10) / 10.0);
        map.put("cosineSimilarity", Math.round(result.cosineSimilarity * 1000) / 1000.0);
        map.put("textSimilarity", Math.round(result.textSimilarity * 1000) / 1000.0);
        map.put("vectorScore", Math.round(result.vectorScore * 10) / 10.0);
        map.put("textScore", Math.round(result.textScore * 10) / 10.0);
        map.put("creditScore", result.creditScore);
        map.put("commonTags", result.commonTags);
        
        map.put("userId", user.getUserId());
        map.put("username", user.getUsername());
        map.put("avatar", user.getAvatar());
        map.put("age", user.getAge());
        map.put("gender", user.getGender());
        
        map.put("hotelId", demand.getHotelId());
        map.put("hotelName", hotel != null ? hotel.getHotelName() : "");
        map.put("city", hotel != null ? hotel.getCity() : "");
        map.put("roomId", demand.getRoomId());
        map.put("roomType", room != null ? room.getRoomType() : "");
        map.put("checkInDate", demand.getCheckInDate());
        map.put("checkOutDate", demand.getCheckOutDate());
        map.put("genderRequirement", demand.getGenderRequirement());
        map.put("genderRequirementText", demand.getGenderRequirementText());
        map.put("remark", demand.getRemark());
        map.put("currentPeople", demand.getCurrentPeople());
        map.put("maxPeople", demand.getMaxPeople());
        
        return map;
    }
    
    /**
     * 匹配结果数据结构
     * 
     * 存储单个候选人的匹配结果，包含：
     * - 基本信息：需求对象、用户对象
     * - 匹配分数：综合匹配分数及各维度分数
     * - 向量相似度：余弦相似度计算结果
     * - 文本相似度：Jaccard相似度计算结果
     * - 位置信息：位置匹配分数
     * - 时间信息：日期匹配分数
     */
    private static class MatchResult {
        ShareDemand demand;
        User user;
        double matchScore;
        double locationScore;
        double dateScore;
        double cosineSimilarity;
        double textSimilarity;
        double vectorScore;
        double textScore;
        int creditScore;
        List<String> commonTags;
    }
}
