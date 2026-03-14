package com.hotelshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareRecordDTO {
    @NotNull(message = "帖子ID不能为空")
    private Integer postId;
    
    private String shareType;
}
