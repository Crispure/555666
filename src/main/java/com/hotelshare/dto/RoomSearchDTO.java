package com.hotelshare.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class RoomSearchDTO {

    private String city;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String roomType;
    private String facilities;
    private Double minPrice;
    private Double maxPrice;
    private Long current = 1L;
    private Long size = 10L;
}
