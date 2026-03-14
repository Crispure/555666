package com.hotelshare.dto;

import lombok.Data;

@Data
public class ImageUploadDTO {
    private Integer hotelId;
    private Integer roomId;
    private String description;
    private Integer sortOrder;
}
