package com.hotelshare.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ShareDemandCreateDTO {
    
    @NotNull(message = "酒店ID不能为空")
    private Integer hotelId;
    
    private Integer roomId;
    
    @NotNull(message = "入住日期不能为空")
    @Future(message = "入住日期必须是未来日期")
    private String checkInDate;
    
    @NotNull(message = "退房日期不能为空")
    @Future(message = "退房日期必须是未来日期")
    private String checkOutDate;
    
    private BigDecimal maxBudget;
    
    private Integer genderRequirement = 0;
    
    private Integer minPeople = 2;
    
    private Integer maxPeople = 2;
    
    private String remark;
    
    private String title;
    
    private String content;
    
    private String images;
}
