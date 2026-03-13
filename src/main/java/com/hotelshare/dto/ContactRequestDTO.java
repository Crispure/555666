package com.hotelshare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ContactRequestDTO {
    @NotNull(message = "拼房请求ID不能为空")
    private Integer requestId;
    
    @NotBlank(message = "联系留言不能为空")
    @Size(max = 200, message = "联系留言最多200字")
    private String message;
    
    @Size(max = 50, message = "联系方式最多50字")
    private String contactInfo;
}
