package com.hotelshare.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareDemandCreateDTO {
    
    @NotNull(message = "酒店ID不能为空")
    private Integer hotelId;
    
    private Integer roomId;
    
    @NotNull(message = "入住日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkInDate;
    
    @NotNull(message = "退房日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;
    
    private BigDecimal maxBudget;
    
    private Integer genderRequirement = 0;
    
    private Integer minPeople = 2;
    
    private Integer maxPeople = 2;
    
    private String remark;
    
    private String title;
    
    private String content;
    
    private String images;
}
