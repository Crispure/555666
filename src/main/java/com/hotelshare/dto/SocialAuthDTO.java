package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SocialAuthDTO {

    @NotNull(message = "认证类型不能为空")
    private Integer authType;

    private String authInfo;
}
