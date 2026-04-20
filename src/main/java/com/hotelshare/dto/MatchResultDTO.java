package com.hotelshare.dto;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class MatchResultDTO {
    private Integer requestId;
    private Integer userId;
    private String username;
    private String avatar;
    private Integer age;
    private Character gender;
    private Integer creditScore;
    private Integer roomId;
    private String roomType;
    private Integer hotelId;
    private String hotelName;
    private String city;
    private Date checkInDate;
    private Date checkOutDate;
    private List<String> commonTags;
    private List<Object> socialAuths;
    private MatchAnalysisDTO matchAnalysis;
}
