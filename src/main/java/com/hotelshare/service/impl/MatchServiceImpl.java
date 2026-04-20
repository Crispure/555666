package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelshare.dto.MatchAnalysisDTO;
import com.hotelshare.dto.MatchResultDTO;
import com.hotelshare.entity.*;
import com.hotelshare.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 拼房匹配服务实现类
 * 
 * 本服务实现了基于多维向量余弦相似度与文本相似度的混合推荐算法，
 * 用于智能匹配具有相似拼房需求的用户。
 * 
 * 算法核心思想：
 * 1. 硬性过滤：基于时间、酒店、性别等约束条件进行初步筛选
 * 2. 向量化计算：将用户的多维数值特征构建为特征向量，计算余弦相似度
 * 3. 文本特征匹配：基于用户简介和需求备注的文本相似度计算
 * 4. 综合加权：融合数值相似度与文本相似度，得到最终匹配分数
 * 
 * @author 毕业设计
 * @version 2.0
 */
@Service
public class MatchServiceImpl implements MatchService {

    private static final Logger logger = LoggerFactory.getLogger(MatchServiceImpl.class);

    /**
     * 信用分阈值：低于此分数的用户不参与匹配
     */
    private static final int CREDIT_THRESHOLD = 60;

    /**
     * 日期灵活度（天数）：允许入住日期前后浮动的天数范围
     */
    private static final int DATE_FLEXIBILITY_DAYS = 3;

    /**
     * 位置匹配奖励系数
     */
    private static final double SAME_ROOM_BONUS = 1.5;
    private static final double SAME_HOTEL_BONUS = 1.3;
    private static final double SAME_CITY_BONUS = 1.1;

    /**
     * 向量相似度权重：余弦相似度在最终评分中的占比（70%）
     */
    private static final double VECTOR_SIMILARITY_WEIGHT = 0.7;

    /**
     * 文本相似度权重：文本相似度在最终评分中的占比（30%）
     */
    private static final double TEXT_SIMILARITY_WEIGHT = 0.3;

    private static final double TAG_SIMILARITY_WEIGHT = 0.25;
    private static final double TAG_BONUS_MAX = 20.0;
    
    private static final double TAG_SCORE_MAX = 50.0;
    private static final double CREDIT_SCORE_MAX = 30.0;
    private static final double BUDGET_SCORE_MAX = 20.0;
    private static final double TAG_SCORE_PER_TAG = 10.0;
    
    private static final List<String> DEFAULT_PREFERENCE_TAGS = Arrays.asList(
        "不抽烟", "早起", "打游戏", "保持安静", "爱干净", "不熬夜", "无宠物"
    );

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
    private ShareRequestService shareRequestService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserTagService userTagService;

    @Autowired
    private InterestTagService interestTagService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private HotelService hotelService;

    @Autowired
    private SocialAuthService socialAuthService;
    
    @Autowired
    private CreditService creditService;

    /**
     * 查找匹配的拼房候选人
     * 
     * 该方法是匹配流程的入口，执行以下步骤：
     * 1. 信用分资格验证
     * 2. 硬性条件过滤（时间、酒店、性别）
     * 3. 混合推荐算法计算匹配分数
     * 4. 按匹配分数排序返回结果
     * 
     * @param userId 当前用户ID
     * @param roomId 目标房间ID
     * @param checkInDate 入住日期
     * @param checkOutDate 退房日期
     * @return 匹配结果列表，按匹配分数降序排列
     */
    @Override
    public List<Map<String, Object>> findMatches(Integer userId, Integer roomId, String checkInDate, String checkOutDate) {
        if (!creditService.isUserEligibleForMatching(userId)) {
            logger.warn("用户 {} 信用分不足，无法参与匹配", userId);
            return new ArrayList<>();
        }

        LocalDate checkIn = LocalDate.parse(checkInDate);
        LocalDate checkOut = LocalDate.parse(checkOutDate);
        
        Room targetRoom = roomService.getById(roomId);
        Integer hotelId = null;
        String city = null;
        
        if (targetRoom != null) {
            hotelId = targetRoom.getHotelId();
            Hotel hotel = hotelService.getById(hotelId);
            if (hotel != null) {
                city = hotel.getCity();
            }
        }

        List<ShareRequest> allCandidates = findAllPotentialCandidates(userId, roomId, hotelId, city, checkIn, checkOut);

        if (allCandidates.isEmpty()) {
            logger.info("未找到符合条件的候选人");
            return new ArrayList<>();
        }

        User currentUser = userService.getById(userId);
        List<UserTag> currentUserTags = userTagService.getTagsByUserId(userId);
        Set<Integer> currentTagIds = currentUserTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());

        List<MatchCandidate> scoredMatches = new ArrayList<>();

        for (ShareRequest candidate : allCandidates) {
            User candidateUser = userService.getById(candidate.getUserId());
            if (candidateUser == null) continue;

            int candidateCreditScore = candidateUser.getCreditScore() != null ? 
                candidateUser.getCreditScore() : CreditService.DEFAULT_CREDIT;
            
            if (candidateCreditScore < CREDIT_THRESHOLD) {
                continue;
            }

            if (!matchesGenderRequirement(candidate, currentUser)) {
                continue;
            }

            MatchCandidate matchCandidate = calculateHybridMatchScore(
                    userId, currentUser, currentTagIds, 
                    candidate, candidateUser, candidateCreditScore,
                    roomId, hotelId, checkIn, checkOut, targetRoom);
            
            if (matchCandidate != null && matchCandidate.matchScore >= 30) {
                scoredMatches.add(matchCandidate);
            }
        }

        scoredMatches.sort((a, b) -> Double.compare(b.matchScore, a.matchScore));

        logger.info("共找到 {} 个匹配结果", scoredMatches.size());

        return scoredMatches.stream()
                .limit(15)
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    /**
     * 计算混合匹配分数
     * 
     * 该方法实现了核心的混合推荐算法：
     * 最终匹配度 = 余弦相似度得分 × 70% + 文本相似度得分 × 30%
     * 
     * @param userId 当前用户ID
     * @param currentUser 当前用户对象
     * @param currentTagIds 当前用户的兴趣标签ID集合
     * @param candidate 候选拼房请求
     * @param candidateUser 候选用户对象
     * @param candidateCreditScore 候选用户信用分
     * @param targetRoomId 目标房间ID
     * @param targetHotelId 目标酒店ID
     * @param targetCheckIn 目标入住日期
     * @param targetCheckOut 目标退房日期
     * @param targetRoom 目标房间对象
     * @return 匹配候选人对象，包含各项评分详情
     */
    private MatchCandidate calculateHybridMatchScore(Integer userId, User currentUser, Set<Integer> currentTagIds,
                                               ShareRequest candidate, User candidateUser, int candidateCreditScore,
                                               Integer targetRoomId, Integer targetHotelId,
                                               LocalDate targetCheckIn, LocalDate targetCheckOut, Room targetRoom) {

        MatchCandidate matchCandidate = new MatchCandidate();
        matchCandidate.requestId = candidate.getRequestId();
        matchCandidate.userId = candidate.getUserId();
        matchCandidate.username = candidateUser.getUsername();
        matchCandidate.avatar = candidateUser.getAvatar();
        matchCandidate.age = candidateUser.getAge();
        matchCandidate.gender = candidateUser.getGender();
        matchCandidate.creditScore = candidateCreditScore;

        Room candidateRoom = roomService.getById(candidate.getRoomId());
        Integer candidateHotelId = candidateRoom != null ? candidateRoom.getHotelId() : null;

        LocalDate candidateCheckIn = candidate.getCheckInDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate candidateCheckOut = candidate.getCheckOutDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        double locationScore = calculateLocationScore(candidate.getRoomId(), candidateHotelId, 
                                                      targetRoomId, targetHotelId);
        matchCandidate.locationScore = locationScore;

        double dateScore = calculateDateScore(targetCheckIn, targetCheckOut, candidateCheckIn, candidateCheckOut);

        double[] currentVector = buildFeatureVector(
                currentUser.getCreditScore(),
                currentUser.getAge(),
                currentUser.getGender(),
                candidate.getGenderRequirement(),
                targetRoom != null ? targetRoom.getPrice() : null,
                dateScore
        );

        double[] candidateVector = buildFeatureVector(
                candidateCreditScore,
                candidateUser.getAge(),
                candidateUser.getGender(),
                candidate.getGenderRequirement(),
                candidateRoom != null ? candidateRoom.getPrice() : null,
                dateScore
        );

        double cosineSimilarity = calculateCosineSimilarity(currentVector, candidateVector);
        matchCandidate.cosineSimilarity = cosineSimilarity;

        String currentText = buildTextFeature(currentUser.getBio(), null);
        String candidateText = buildTextFeature(candidateUser.getBio(), candidate.getRemark());
        double textSimilarity = calculateTextSimilarity(currentText, candidateText);
        matchCandidate.textSimilarity = textSimilarity;

        double vectorScore = cosineSimilarity * 100;
        double textScore = textSimilarity * 100;

        double hybridScore = vectorScore * VECTOR_SIMILARITY_WEIGHT + textScore * TEXT_SIMILARITY_WEIGHT;

        hybridScore *= locationScore;

        matchCandidate.matchScore = hybridScore;
        matchCandidate.vectorScore = vectorScore;
        matchCandidate.textScore = textScore;
        matchCandidate.dateScore = dateScore;

        matchCandidate.commonTags = getCommonTagNames(currentTagIds, 
                userTagService.getTagsByUserId(candidate.getUserId()).stream()
                        .map(UserTag::getTagId).collect(Collectors.toSet()));
        matchCandidate.socialAuths = socialAuthService.getByUserId(candidate.getUserId());
        matchCandidate.roomId = candidate.getRoomId();
        matchCandidate.roomType = candidateRoom != null ? candidateRoom.getRoomType() : "";
        matchCandidate.hotelId = candidateHotelId;
        
        Hotel candidateHotel = candidateHotelId != null ? hotelService.getById(candidateHotelId) : null;
        matchCandidate.hotelName = candidateHotel != null ? candidateHotel.getHotelName() : "";
        matchCandidate.city = candidateHotel != null ? candidateHotel.getCity() : "";
        matchCandidate.checkInDate = candidate.getCheckInDate();
        matchCandidate.checkOutDate = candidate.getCheckOutDate();

        logger.debug("匹配计算 - 用户: {}, 余弦相似度: {:.4f}, 文本相似度: {:.4f}, 综合分数: {:.2f}",
                candidateUser.getUsername(), cosineSimilarity, textSimilarity, hybridScore);

        return matchCandidate;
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

    /**
     * 查找所有潜在候选人
     * 
     * 采用分层检索策略，依次查找：
     * 1. 完全匹配（同一房间、同一日期）
     * 2. 同酒店匹配（同一酒店、相近日期）
     * 3. 同城市匹配（同一城市、相近日期）
     * 
     * 使用LinkedHashSet保证结果不重复且保持插入顺序。
     */
    private List<ShareRequest> findAllPotentialCandidates(Integer userId, Integer roomId, Integer hotelId, String city,
                                                          LocalDate checkIn, LocalDate checkOut) {
        Set<ShareRequest> candidates = new LinkedHashSet<>();
        
        candidates.addAll(findExactMatches(userId, roomId, checkIn, checkOut));
        
        if (hotelId != null) {
            candidates.addAll(findSameHotelMatches(userId, hotelId, roomId, checkIn, checkOut));
        }
        
        if (city != null) {
            candidates.addAll(findSameCityMatches(userId, city, hotelId, roomId, checkIn, checkOut));
        }

        return new ArrayList<>(candidates);
    }

    private List<ShareRequest> findExactMatches(Integer userId, Integer roomId, 
                                                LocalDate checkIn, LocalDate checkOut) {
        LambdaQueryWrapper<ShareRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareRequest::getRoomId, roomId)
                .eq(ShareRequest::getCheckInDate, java.sql.Date.valueOf(checkIn))
                .eq(ShareRequest::getCheckOutDate, java.sql.Date.valueOf(checkOut))
                .ne(ShareRequest::getUserId, userId)
                .eq(ShareRequest::getStatus, 0);
        return shareRequestService.list(wrapper);
    }

    private List<ShareRequest> findSameHotelMatches(Integer userId, Integer hotelId, Integer excludeRoomId,
                                                    LocalDate checkIn, LocalDate checkOut) {
        List<Room> hotelRooms = roomService.getRoomsByHotelId(hotelId);
        if (hotelRooms.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Integer> roomIds = hotelRooms.stream()
                .filter(r -> !r.getRoomId().equals(excludeRoomId))
                .map(Room::getRoomId)
                .collect(Collectors.toSet());

        if (roomIds.isEmpty()) {
            return new ArrayList<>();
        }

        LocalDate startDate = checkIn.minusDays(DATE_FLEXIBILITY_DAYS);
        LocalDate endDate = checkOut.plusDays(DATE_FLEXIBILITY_DAYS);

        LambdaQueryWrapper<ShareRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ShareRequest::getRoomId, roomIds)
                .ge(ShareRequest::getCheckInDate, java.sql.Date.valueOf(startDate))
                .le(ShareRequest::getCheckOutDate, java.sql.Date.valueOf(endDate))
                .ne(ShareRequest::getUserId, userId)
                .eq(ShareRequest::getStatus, 0);
        return shareRequestService.list(wrapper);
    }

    private List<ShareRequest> findSameCityMatches(Integer userId, String city, Integer excludeHotelId, 
                                                   Integer excludeRoomId, LocalDate checkIn, LocalDate checkOut) {
        List<Hotel> cityHotels = hotelService.getHotelsByCity(city);
        if (cityHotels.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Integer> hotelIds = cityHotels.stream()
                .filter(h -> !h.getHotelId().equals(excludeHotelId))
                .map(Hotel::getHotelId)
                .collect(Collectors.toSet());

        if (hotelIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Room> cityRooms = new ArrayList<>();
        for (Integer hid : hotelIds) {
            cityRooms.addAll(roomService.getRoomsByHotelId(hid));
        }

        if (cityRooms.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Integer> roomIds = cityRooms.stream()
                .filter(r -> !r.getRoomId().equals(excludeRoomId))
                .map(Room::getRoomId)
                .collect(Collectors.toSet());

        LocalDate startDate = checkIn.minusDays(DATE_FLEXIBILITY_DAYS);
        LocalDate endDate = checkOut.plusDays(DATE_FLEXIBILITY_DAYS);

        LambdaQueryWrapper<ShareRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ShareRequest::getRoomId, roomIds)
                .ge(ShareRequest::getCheckInDate, java.sql.Date.valueOf(startDate))
                .le(ShareRequest::getCheckOutDate, java.sql.Date.valueOf(endDate))
                .ne(ShareRequest::getUserId, userId)
                .eq(ShareRequest::getStatus, 0);
        return shareRequestService.list(wrapper);
    }

    /**
     * 性别要求匹配验证
     * 
     * 检查当前用户是否满足候选拼房请求的性别要求。
     * 
     * @param candidate 候选拼房请求
     * @param currentUser 当前用户
     * @return 是否满足性别要求
     */
    private boolean matchesGenderRequirement(ShareRequest candidate, User currentUser) {
        if (candidate.getGenderRequirement() == null || candidate.getGenderRequirement() == 0) {
            return true;
        }
        
        Character userGender = currentUser.getGender();
        char genderChar = userGender != null ? userGender : ' ';
        
        return !((candidate.getGenderRequirement() == 1 && genderChar != 'M') ||
                 (candidate.getGenderRequirement() == 2 && genderChar != 'F'));
    }

    /**
     * 计算位置匹配分数
     * 
     * 根据房间、酒店、城市的匹配程度给予不同的奖励系数：
     * - 同房间：1.5倍
     * - 同酒店不同房间：1.3倍
     * - 同城市不同酒店：1.1倍
     */
    private double calculateLocationScore(Integer candidateRoomId, Integer candidateHotelId,
                                          Integer targetRoomId, Integer targetHotelId) {
        if (candidateRoomId.equals(targetRoomId)) {
            return SAME_ROOM_BONUS;
        } else if (candidateHotelId != null && candidateHotelId.equals(targetHotelId)) {
            return SAME_HOTEL_BONUS;
        }
        return 1.0;
    }

    /**
     * 计算日期匹配分数
     * 
     * 基于入住日期和退房日期的差异计算匹配分数。
     * 日期完全相同得1分，差异越大分数越低。
     */
    private double calculateDateScore(LocalDate targetCheckIn, LocalDate targetCheckOut,
                                      LocalDate candidateCheckIn, LocalDate candidateCheckOut) {
        long checkInDiff = Math.abs(ChronoUnit.DAYS.between(targetCheckIn, candidateCheckIn));
        long checkOutDiff = Math.abs(ChronoUnit.DAYS.between(targetCheckOut, candidateCheckOut));
        
        double maxDiff = Math.max(checkInDiff, checkOutDiff);
        
        if (maxDiff == 0) {
            return 1.0;
        } else if (maxDiff <= DATE_FLEXIBILITY_DAYS) {
            return 1.0 - (maxDiff / (DATE_FLEXIBILITY_DAYS * 2.0));
        }
        return 0.5;
    }

    private List<String> getCommonTagNames(Set<Integer> tagIds1, Set<Integer> tagIds2) {
        Set<Integer> common = new HashSet<>(tagIds1);
        common.retainAll(tagIds2);

        return common.stream()
                .map(tagId -> {
                    InterestTag tag = interestTagService.getById(tagId);
                    return tag != null ? tag.getTagName() : "";
                })
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toList());
    }

    private Map<String, Object> toMap(MatchCandidate candidate) {
        Map<String, Object> map = new HashMap<>();
        map.put("requestId", candidate.requestId);
        map.put("userId", candidate.userId);
        map.put("username", candidate.username);
        map.put("avatar", candidate.avatar);
        map.put("age", candidate.age);
        map.put("gender", candidate.gender);
        map.put("score", candidate.matchScore);
        map.put("creditScore", candidate.creditScore);
        map.put("commonTags", candidate.commonTags);
        map.put("socialAuths", candidate.socialAuths);
        map.put("roomId", candidate.roomId);
        map.put("roomType", candidate.roomType);
        map.put("hotelId", candidate.hotelId);
        map.put("hotelName", candidate.hotelName);
        map.put("city", candidate.city);
        map.put("checkInDate", candidate.checkInDate);
        map.put("checkOutDate", candidate.checkOutDate);
        map.put("locationScore", candidate.locationScore);
        map.put("dateScore", candidate.dateScore);
        map.put("cosineSimilarity", candidate.cosineSimilarity);
        map.put("textSimilarity", candidate.textSimilarity);
        map.put("vectorScore", candidate.vectorScore);
        map.put("textScore", candidate.textScore);
        return map;
    }

    @Override
    public Map<String, Object> generatePosterData(ShareRequest shareRequest) {
        Map<String, Object> posterData = new HashMap<>();

        Room room = roomService.getById(shareRequest.getRoomId());
        Hotel hotel = room != null ? hotelService.getById(room.getHotelId()) : null;
        User user = userService.getById(shareRequest.getUserId());

        posterData.put("title", "寻找拼房伙伴");
        posterData.put("hotelName", hotel != null ? hotel.getHotelName() : "未知酒店");
        posterData.put("city", hotel != null ? hotel.getCity() : "");
        posterData.put("roomType", room != null ? room.getRoomType() : "");
        posterData.put("price", room != null ? room.getPrice() : 0);
        posterData.put("checkInDate", shareRequest.getCheckInDate());
        posterData.put("checkOutDate", shareRequest.getCheckOutDate());
        posterData.put("username", user != null ? user.getUsername() : "");
        posterData.put("qrCodeUrl", "https://example.com/share/" + shareRequest.getRequestId());

        return posterData;
    }

    @Override
    public List<MatchResultDTO> findMatchesWithTags(Integer userId, Integer roomId, String checkInDate, String checkOutDate, List<String> selectedTags) {
        if (!creditService.isUserEligibleForMatching(userId)) {
            logger.warn("用户 {} 信用分不足，无法参与匹配", userId);
            return new ArrayList<>();
        }

        LocalDate checkIn = LocalDate.parse(checkInDate);
        LocalDate checkOut = LocalDate.parse(checkOutDate);
        
        Room targetRoom = roomService.getById(roomId);
        Integer hotelId = null;
        String city = null;
        
        if (targetRoom != null) {
            hotelId = targetRoom.getHotelId();
            Hotel hotel = hotelService.getById(hotelId);
            if (hotel != null) {
                city = hotel.getCity();
            }
        }

        List<ShareRequest> allCandidates = findAllPotentialCandidates(userId, roomId, hotelId, city, checkIn, checkOut);

        if (allCandidates.isEmpty()) {
            logger.info("未找到符合条件的候选人");
            return new ArrayList<>();
        }

        User currentUser = userService.getById(userId);
        List<UserTag> currentUserTags = userTagService.getTagsByUserId(userId);
        Set<Integer> currentTagIds = currentUserTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());
        
        Set<String> selectedTagSet = selectedTags != null ? new HashSet<>(selectedTags) : new HashSet<>();

        List<MatchCandidate> scoredMatches = new ArrayList<>();

        for (ShareRequest candidate : allCandidates) {
            User candidateUser = userService.getById(candidate.getUserId());
            if (candidateUser == null) continue;

            int candidateCreditScore = candidateUser.getCreditScore() != null ? 
                candidateUser.getCreditScore() : CreditService.DEFAULT_CREDIT;
            
            if (candidateCreditScore < CREDIT_THRESHOLD) {
                continue;
            }

            if (!matchesGenderRequirement(candidate, currentUser)) {
                continue;
            }

            MatchCandidate matchCandidate = calculateHybridMatchScoreWithTags(
                    userId, currentUser, currentTagIds, selectedTagSet,
                    candidate, candidateUser, candidateCreditScore,
                    roomId, hotelId, checkIn, checkOut, targetRoom);
            
            if (matchCandidate != null && matchCandidate.matchScore >= 30) {
                scoredMatches.add(matchCandidate);
            }
        }

        scoredMatches.sort((a, b) -> Double.compare(b.matchScore, a.matchScore));

        logger.info("共找到 {} 个匹配结果", scoredMatches.size());

        return scoredMatches.stream()
                .limit(15)
                .map(this::toMatchResultDTO)
                .collect(Collectors.toList());
    }

    private MatchCandidate calculateHybridMatchScoreWithTags(Integer userId, User currentUser, Set<Integer> currentTagIds,
                                                      Set<String> selectedTags, ShareRequest candidate, User candidateUser, 
                                                      int candidateCreditScore, Integer targetRoomId, Integer targetHotelId,
                                                      LocalDate targetCheckIn, LocalDate targetCheckOut, Room targetRoom) {

        MatchCandidate matchCandidate = new MatchCandidate();
        matchCandidate.requestId = candidate.getRequestId();
        matchCandidate.userId = candidate.getUserId();
        matchCandidate.username = candidateUser.getUsername();
        matchCandidate.avatar = candidateUser.getAvatar();
        matchCandidate.age = candidateUser.getAge();
        matchCandidate.gender = candidateUser.getGender();
        matchCandidate.creditScore = candidateCreditScore;

        Room candidateRoom = roomService.getById(candidate.getRoomId());
        Integer candidateHotelId = candidateRoom != null ? candidateRoom.getHotelId() : null;

        LocalDate candidateCheckIn = candidate.getCheckInDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate candidateCheckOut = candidate.getCheckOutDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        double locationScore = calculateLocationScore(candidate.getRoomId(), candidateHotelId, 
                                                      targetRoomId, targetHotelId);
        matchCandidate.locationScore = locationScore;

        double dateScore = calculateDateScore(targetCheckIn, targetCheckOut, candidateCheckIn, candidateCheckOut);
        matchCandidate.dateScore = dateScore;

        List<UserTag> candidateUserTags = userTagService.getTagsByUserId(candidate.getUserId());
        Set<Integer> candidateTagIds = candidateUserTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());
        List<String> candidateTagNames = candidateTagIds.stream()
                .map(tagId -> {
                    InterestTag tag = interestTagService.getById(tagId);
                    return tag != null ? tag.getTagName() : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        matchCandidate.candidateTags = candidateTagNames;

        double tagScore = calculateNewTagScore(selectedTags, candidateTagNames);
        matchCandidate.tagScore = tagScore;
        matchCandidate.matchedTagCount = calculateMatchedTagCount(selectedTags, candidateTagNames);
        matchCandidate.totalTagCount = selectedTags.size();

        double creditScoreValue = calculateNewCreditScore(candidateCreditScore);
        matchCandidate.creditNormScore = creditScoreValue;

        BigDecimal currentBudget = targetRoom != null ? targetRoom.getPrice() : null;
        BigDecimal candidateBudget = candidateRoom != null ? candidateRoom.getPrice() : null;
        double budgetScore = calculateNewBudgetScore(currentBudget, candidateBudget);
        matchCandidate.budgetScore = budgetScore;

        double totalScore = tagScore + creditScoreValue + budgetScore;
        matchCandidate.matchScore = totalScore;

        matchCandidate.commonTags = getMatchedTagNames(selectedTags, candidateTagNames);
        matchCandidate.socialAuths = socialAuthService.getByUserId(candidate.getUserId());
        matchCandidate.roomId = candidate.getRoomId();
        matchCandidate.roomType = candidateRoom != null ? candidateRoom.getRoomType() : "";
        matchCandidate.hotelId = candidateHotelId;
        
        Hotel candidateHotel = candidateHotelId != null ? hotelService.getById(candidateHotelId) : null;
        matchCandidate.hotelName = candidateHotel != null ? candidateHotel.getHotelName() : "";
        matchCandidate.city = candidateHotel != null ? candidateHotel.getCity() : "";
        matchCandidate.checkInDate = candidate.getCheckInDate();
        matchCandidate.checkOutDate = candidate.getCheckOutDate;

        matchCandidate.matchRate = totalScore;
        matchCandidate.reason = generateMatchReason(tagScore, creditScoreValue, budgetScore, matchCandidate.matchedTagCount);

        logger.debug("匹配计算 - 用户: {}, 标签分: {:.2f}, 信用分: {:.2f}, 预算分: {:.2f}, 总分: {:.2f}",
                candidateUser.getUsername(), tagScore, creditScoreValue, budgetScore, totalScore);

        return matchCandidate;
    }

    private double calculateNewTagScore(Set<String> selectedTags, List<String> candidateTags) {
        if (selectedTags == null || selectedTags.isEmpty()) {
            return 0.0;
        }
        
        if (candidateTags == null || candidateTags.isEmpty()) {
            return 0.0;
        }
        
        Set<String> candidateTagSet = new HashSet<>(candidateTags);
        Set<String> intersection = new HashSet<>(selectedTags);
        intersection.retainAll(candidateTagSet);
        
        double score = intersection.size() * TAG_SCORE_PER_TAG;
        return Math.min(score, TAG_SCORE_MAX);
    }

    private double calculateNewCreditScore(int creditScore) {
        if (creditScore >= 100) {
            return CREDIT_SCORE_MAX;
        } else if (creditScore >= 90) {
            return CREDIT_SCORE_MAX * 0.9;
        } else if (creditScore >= 80) {
            return CREDIT_SCORE_MAX * 0.8;
        } else if (creditScore >= 70) {
            return CREDIT_SCORE_MAX * 0.7;
        } else if (creditScore >= 60) {
            return CREDIT_SCORE_MAX * 0.6;
        } else {
            return CREDIT_SCORE_MAX * (creditScore / 100.0);
        }
    }

    private double calculateNewBudgetScore(BigDecimal currentBudget, BigDecimal candidateBudget) {
        if (currentBudget == null || candidateBudget == null) {
            return BUDGET_SCORE_MAX * 0.5;
        }
        
        double currentVal = currentBudget.doubleValue();
        double candidateVal = candidateBudget.doubleValue();
        
        if (currentVal == 0 && candidateVal == 0) {
            return BUDGET_SCORE_MAX;
        }
        
        double diff = Math.abs(currentVal - candidateVal);
        double maxVal = Math.max(currentVal, candidateVal);
        
        if (maxVal == 0) {
            return BUDGET_SCORE_MAX;
        }
        
        double similarity = 1.0 - (diff / maxVal);
        return Math.max(0, similarity * BUDGET_SCORE_MAX);
    }

    private List<String> getMatchedTagNames(Set<String> selectedTags, List<String> candidateTags) {
        if (selectedTags == null || selectedTags.isEmpty() || candidateTags == null || candidateTags.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<String> candidateTagSet = new HashSet<>(candidateTags);
        return selectedTags.stream()
                .filter(candidateTagSet::contains)
                .collect(Collectors.toList());
    }

    private String generateMatchReason(double tagScore, double creditScore, double budgetScore, int matchedTagCount) {
        List<String> reasons = new ArrayList<>();
        
        if (tagScore >= 30) {
            reasons.add("标签高度契合" + (matchedTagCount > 0 ? "(" + matchedTagCount + "个共同标签)" : ""));
        } else if (tagScore >= 10) {
            reasons.add("标签部分匹配");
        }
        
        if (creditScore >= CREDIT_SCORE_MAX * 0.8) {
            reasons.add("信用优秀");
        } else if (creditScore >= CREDIT_SCORE_MAX * 0.6) {
            reasons.add("信用良好");
        }
        
        if (budgetScore >= BUDGET_SCORE_MAX * 0.8) {
            reasons.add("预算相近");
        } else if (budgetScore >= BUDGET_SCORE_MAX * 0.5) {
            reasons.add("预算基本匹配");
        }
        
        if (reasons.isEmpty()) {
            return "基本匹配";
        }
        
        return String.join("、", reasons);
    }

    private MatchResultDTO toMatchResultDTO(MatchCandidate candidate) {
        MatchResultDTO dto = new MatchResultDTO();
        dto.setRequestId(candidate.requestId);
        dto.setUserId(candidate.userId);
        dto.setUsername(candidate.username);
        dto.setAvatar(candidate.avatar);
        dto.setAge(candidate.age);
        dto.setGender(candidate.gender);
        dto.setCreditScore(candidate.creditScore);
        dto.setRoomId(candidate.roomId);
        dto.setRoomType(candidate.roomType);
        dto.setHotelId(candidate.hotelId);
        dto.setHotelName(candidate.hotelName);
        dto.setCity(candidate.city);
        dto.setCheckInDate(candidate.checkInDate);
        dto.setCheckOutDate(candidate.checkOutDate);
        dto.setCommonTags(candidate.commonTags);
        dto.setSocialAuths(candidate.socialAuths != null ? 
                candidate.socialAuths.stream().map(auth -> (Object) auth).collect(Collectors.toList()) : 
                new ArrayList<>());
        
        MatchAnalysisDTO analysis = new MatchAnalysisDTO();
        analysis.setTotalScore(candidate.matchScore);
        analysis.setTagScore(candidate.tagScore != null ? candidate.tagScore : 0);
        analysis.setBudgetScore(candidate.budgetScore != null ? candidate.budgetScore : 10);
        analysis.setCreditScore(candidate.creditNormScore != null ? candidate.creditNormScore : 18);
        analysis.setDateScore(candidate.dateScore * 100);
        analysis.setLocationScore(candidate.locationScore * 100);
        analysis.setTextScore(candidate.textScore);
        analysis.setVectorScore(candidate.vectorScore);
        analysis.setCosineSimilarity(candidate.cosineSimilarity);
        analysis.setMatchedTagCount(candidate.matchedTagCount != null ? candidate.matchedTagCount : 0);
        analysis.setTotalTagCount(candidate.totalTagCount != null ? candidate.totalTagCount : 0);
        analysis.setMatchedTags(candidate.commonTags);
        analysis.setCandidateTags(candidate.candidateTags);
        analysis.setMatchRate(candidate.matchRate);
        analysis.setReason(candidate.reason);
        
        double timeMatchRate = Math.min(100, candidate.dateScore * 100);
        double habitMatchRate = Math.min(100, (candidate.tagScore != null ? candidate.tagScore : 0) / TAG_SCORE_MAX * 100);
        double economyMatchRate = Math.min(100, (candidate.budgetScore != null ? candidate.budgetScore : 0) / BUDGET_SCORE_MAX * 100);
        
        analysis.setTimeMatchRate(timeMatchRate);
        analysis.setHabitMatchRate(habitMatchRate);
        analysis.setEconomyMatchRate(economyMatchRate);
        
        analysis.calculateMatchLevel();
        
        dto.setMatchAnalysis(analysis);
        return dto;
    }

    public List<String> getDefaultPreferenceTags() {
        return DEFAULT_PREFERENCE_TAGS;
    }

    /**
     * 匹配候选人数据结构
     * 
     * 存储单个候选人的匹配结果，包含：
     * - 基本信息：用户ID、用户名、头像等
     * - 匹配分数：综合匹配分数及各维度分数
     * - 向量相似度：余弦相似度计算结果
     * - 文本相似度：Jaccard相似度计算结果
     * - 位置信息：房间、酒店、城市信息
     * - 时间信息：入住、退房日期
     */
    private static class MatchCandidate {
        Integer requestId;
        Integer userId;
        String username;
        String avatar;
        Integer age;
        Character gender;
        double matchScore;
        int creditScore;
        double locationScore;
        double dateScore;
        double cosineSimilarity;
        double textSimilarity;
        double vectorScore;
        double textScore;
        Double tagScore;
        Double budgetScore;
        Double creditNormScore;
        Integer matchedTagCount;
        Integer totalTagCount;
        List<String> candidateTags;
        List<String> commonTags;
        List<SocialAuth> socialAuths;
        Integer roomId;
        String roomType;
        Integer hotelId;
        String hotelName;
        String city;
        Date checkInDate;
        Date checkOutDate;
        double matchRate;
        String reason;
    }
}
