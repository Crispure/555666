package com.hotelshare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class RoomDTO {

    @NotNull(message = "酒店ID不能为空")
    private Integer hotelId;

    @NotBlank(message = "房间类型不能为空")
    private String roomType;

    @NotNull(message = "价格不能为空")
    @Positive(message = "价格必须大于0")
    private BigDecimal price;

    @NotNull(message = "最大入住人数不能为空")
    @Positive(message = "最大入住人数必须大于0")
    private Integer maxPeople;

    private Integer currentPeople = 0;

    private Integer status = 0;

    private String description;
}
