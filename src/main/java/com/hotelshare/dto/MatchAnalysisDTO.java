package com.hotelshare.dto;

import lombok.Data;
import java.util.List;

@Data
public class MatchAnalysisDTO {
    private double totalScore;
    private double tagScore;
    private double budgetScore;
    private double creditScore;
    private double dateScore;
    private double locationScore;
    private double textScore;
    private double vectorScore;
    private double cosineSimilarity;
    private int matchedTagCount;
    private int totalTagCount;
    private List<String> matchedTags;
    private List<String> candidateTags;
    private String matchLevel;
    private double matchRate;
    private String reason;
    
    private double timeMatchRate;
    private double habitMatchRate;
    private double economyMatchRate;
    
    public void calculateMatchLevel() {
        if (matchRate >= 80) {
            matchLevel = "优秀匹配";
        } else if (matchRate >= 60) {
            matchLevel = "良好匹配";
        } else if (matchRate >= 40) {
            matchLevel = "一般匹配";
        } else {
            matchLevel = "较低匹配";
        }
    }
}
