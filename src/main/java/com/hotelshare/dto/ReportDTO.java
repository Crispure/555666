package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReportDTO {
    private Integer reportedUserId;
    
    @NotNull(message = "举报类型不能为空")
    private Integer reportType;
    
    private Integer relatedId;
    
    @NotNull(message = "举报原因不能为空")
    private Integer reason;
    
    private String description;
}
