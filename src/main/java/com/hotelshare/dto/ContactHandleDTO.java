package com.hotelshare.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ContactHandleDTO {
    @NotNull(message = "状态不能为空")
    @Min(value = 1, message = "状态值必须为1或2")
    @Max(value = 2, message = "状态值必须为1或2")
    private Integer status;
}
