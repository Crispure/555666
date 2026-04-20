package com.hotelshare.service;

import com.hotelshare.dto.MatchResultDTO;
import com.hotelshare.entity.ShareRequest;

import java.util.List;
import java.util.Map;

public interface MatchService {
    
    List<Map<String, Object>> findMatches(Integer userId, Integer roomId, String checkInDate, String checkOutDate);
    
    List<MatchResultDTO> findMatchesWithTags(Integer userId, Integer roomId, String checkInDate, String checkOutDate, List<String> selectedTags);
    
    Map<String, Object> generatePosterData(ShareRequest shareRequest);
}
