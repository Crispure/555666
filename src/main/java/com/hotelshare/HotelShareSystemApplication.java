package com.hotelshare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.hotelshare.mapper")
public class HotelShareSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HotelShareSystemApplication.class, args);
    }
}