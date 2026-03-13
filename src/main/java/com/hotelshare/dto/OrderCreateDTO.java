package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateDTO {

    @NotNull(message = "匹配ID不能为空")
    private Integer matchId;
}
