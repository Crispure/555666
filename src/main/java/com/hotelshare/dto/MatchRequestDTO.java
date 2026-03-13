package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class MatchRequestDTO {

    @NotNull(message = "房间ID不能为空")
    private Integer roomId;

    @NotNull(message = "入住日期不能为空")
    private LocalDate checkInDate;

    @NotNull(message = "退房日期不能为空")
    private LocalDate checkOutDate;

    private Integer genderRequirement;
}
