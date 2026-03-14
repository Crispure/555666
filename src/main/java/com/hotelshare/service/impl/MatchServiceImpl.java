package com.hotelshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelshare.entity.*;
import com.hotelshare.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchServiceImpl implements MatchService {

    private static final int CREDIT_THRESHOLD = 60;
    private static final int TAG_MATCH_SCORE_WEIGHT = 10;
    private static final int CREDIT_SCORE_WEIGHT = 1;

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

    @Override
    public List<Map<String, Object>> findMatches(Integer userId, Integer roomId, String checkInDate, String checkOutDate) {
        if (!creditService.isUserEligibleForMatching(userId)) {
            return new ArrayList<>();
        }

        LocalDate checkIn = LocalDate.parse(checkInDate);
        LocalDate checkOut = LocalDate.parse(checkOutDate);

        LambdaQueryWrapper<ShareRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareRequest::getRoomId, roomId)
                .eq(ShareRequest::getCheckInDate, java.sql.Date.valueOf(checkIn))
                .eq(ShareRequest::getCheckOutDate, java.sql.Date.valueOf(checkOut))
                .ne(ShareRequest::getUserId, userId)
                .eq(ShareRequest::getStatus, 0);

        List<ShareRequest> candidates = shareRequestService.list(wrapper);

        if (candidates.isEmpty()) {
            return new ArrayList<>();
        }

        User currentUser = userService.getById(userId);
        List<UserTag> currentUserTags = userTagService.getTagsByUserId(userId);
        Set<Integer> currentTagIds = currentUserTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toSet());

        List<MatchCandidate> scoredMatches = new ArrayList<>();

        for (ShareRequest candidate : candidates) {
            User candidateUser = userService.getById(candidate.getUserId());
            if (candidateUser == null) continue;

            int candidateCreditScore = candidateUser.getCreditScore() != null ? 
                candidateUser.getCreditScore() : CreditService.DEFAULT_CREDIT;
            
            if (candidateCreditScore < CREDIT_THRESHOLD) {
                continue;
            }

            if (candidate.getGenderRequirement() != null && candidate.getGenderRequirement() != 0) {
                Character userGender = currentUser.getGender();
                char genderChar = userGender != null ? userGender : ' ';
                if ((candidate.getGenderRequirement() == 1 && genderChar != 'M') ||
                    (candidate.getGenderRequirement() == 2 && genderChar != 'F')) {
                    continue;
                }
            }

            List<UserTag> candidateTags = userTagService.getTagsByUserId(candidate.getUserId());
            Set<Integer> candidateTagIds = candidateTags.stream()
                    .map(UserTag::getTagId)
                    .collect(Collectors.toSet());

            int tagMatchScore = calculateTagMatchScore(currentTagIds, candidateTagIds);
            
            int creditScore = candidateCreditScore;
            
            int totalScore = tagMatchScore * TAG_MATCH_SCORE_WEIGHT + creditScore * CREDIT_SCORE_WEIGHT;

            MatchCandidate matchCandidate = new MatchCandidate();
            matchCandidate.requestId = candidate.getRequestId();
            matchCandidate.userId = candidate.getUserId();
            matchCandidate.username = candidateUser.getUsername();
            matchCandidate.avatar = candidateUser.getAvatar();
            matchCandidate.age = candidateUser.getAge();
            matchCandidate.gender = candidateUser.getGender();
            matchCandidate.tagMatchScore = tagMatchScore;
            matchCandidate.creditScore = creditScore;
            matchCandidate.totalScore = totalScore;
            matchCandidate.commonTags = getCommonTagNames(currentTagIds, candidateTagIds);
            matchCandidate.socialAuths = socialAuthService.getByUserId(candidate.getUserId());

            scoredMatches.add(matchCandidate);
        }

        scoredMatches.sort((a, b) -> {
            int scoreCompare = Integer.compare(b.totalScore, a.totalScore);
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            return Integer.compare(b.creditScore, a.creditScore);
        });

        return scoredMatches.stream()
                .limit(10)
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    private int calculateTagMatchScore(Set<Integer> set1, Set<Integer> set2) {
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0;
        }
        
        Set<Integer> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        return intersection.size();
    }

    private double calculateJaccardSimilarity(Set<Integer> set1, Set<Integer> set2) {
        if (set1.isEmpty() && set2.isEmpty()) {
            return 1.0;
        }
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0.0;
        }

        Set<Integer> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<Integer> union = new HashSet<>(set1);
        union.addAll(set2);

        return (double) intersection.size() / union.size();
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
        } else {
            return 0.2;
        }
    }

    private double calculateCreditScore(Integer userId) {
        List<SocialAuth> auths = socialAuthService.getByUserId(userId);
        if (auths == null || auths.isEmpty()) {
            return 0.5;
        }

        long verifiedCount = auths.stream().filter(auth -> auth.getAuthStatus() == 1).count();
        return Math.min(1.0, 0.3 + (verifiedCount * 0.2));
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
        map.put("tagMatchScore", candidate.tagMatchScore);
        map.put("creditScore", candidate.creditScore);
        map.put("score", candidate.totalScore);
        map.put("commonTags", candidate.commonTags);
        map.put("socialAuths", candidate.socialAuths);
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

    private static class MatchCandidate {
        Integer requestId;
        Integer userId;
        String username;
        String avatar;
        Integer age;
        Character gender;
        int tagMatchScore;
        int creditScore;
        int totalScore;
        List<String> commonTags;
        List<SocialAuth> socialAuths;
    }
}
