package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("Hotel")
public class Hotel {
    @TableId(type = IdType.AUTO)
    private Integer hotelId;
    private String hotelName;
    private String city;
    private String address;
    private Integer starLevel;
    private String description;
    private String facilities;
    private String contactPhone;
    private Date createTime;
    private Date updateTime;
}