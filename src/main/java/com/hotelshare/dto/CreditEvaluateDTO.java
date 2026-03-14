package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreditEvaluateDTO {
    @NotNull(message = "被评价用户ID不能为空")
    private Integer userId;
    
    @NotNull(message = "匹配ID不能为空")
    private Integer matchId;
    
    @NotNull(message = "评价类型不能为空")
    private Boolean isPositive;
    
    private String description;
}
