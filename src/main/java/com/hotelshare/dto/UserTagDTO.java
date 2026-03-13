package com.hotelshare.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class UserTagDTO {

    @NotEmpty(message = "标签列表不能为空")
    private List<Integer> tagIds;
}
