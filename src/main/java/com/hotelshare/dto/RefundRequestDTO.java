package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RefundRequestDTO {
    @NotNull(message = "订单ID不能为空")
    private Integer orderId;
    
    @NotNull(message = "退款原因不能为空")
    private String refundReason;
}
