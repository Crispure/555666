package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class UserTagDTO {

    @NotNull(message = "标签列表不能为空")
    private List<Integer> tagIds;
}
