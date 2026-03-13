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

    @Override
    public List<Map<String, Object>> findMatches(Integer userId, Integer roomId, String checkInDate, String checkOutDate) {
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

        List<Map<String, Object>> scoredMatches = new ArrayList<>();

        for (ShareRequest candidate : candidates) {
            User candidateUser = userService.getById(candidate.getUserId());
            if (candidateUser == null) continue;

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

            double tagScore = calculateJaccardSimilarity(currentTagIds, candidateTagIds);

            double ageScore = calculateAgeScore(currentUser.getAge(), candidateUser.getAge());
            double creditScore = calculateCreditScore(candidate.getUserId());

            double totalScore = tagScore * 0.5 + ageScore * 0.2 + creditScore * 0.3;

            Map<String, Object> matchInfo = new HashMap<>();
            matchInfo.put("requestId", candidate.getRequestId());
            matchInfo.put("userId", candidate.getUserId());
            matchInfo.put("username", candidateUser.getUsername());
            matchInfo.put("avatar", candidateUser.getAvatar());
            matchInfo.put("age", candidateUser.getAge());
            matchInfo.put("gender", candidateUser.getGender());
            matchInfo.put("score", Math.round(totalScore * 100));
            matchInfo.put("tagScore", Math.round(tagScore * 100));
            matchInfo.put("commonTags", getCommonTagNames(currentTagIds, candidateTagIds));
            matchInfo.put("socialAuths", socialAuthService.getByUserId(candidate.getUserId()));

            scoredMatches.add(matchInfo);
        }

        scoredMatches.sort((a, b) -> ((Integer) b.get("score")).compareTo((Integer) a.get("score")));

        return scoredMatches.stream().limit(10).collect(Collectors.toList());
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
}
