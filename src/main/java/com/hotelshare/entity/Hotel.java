package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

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
    
    @TableField(exist = false)
    private BigDecimal minPrice;
    
    @TableField(exist = false)
    private List<Room> rooms;
    
    @TableField(exist = false)
    private Double avgRating;
    
    @TableField(exist = false)
    private Integer reviewCount;
}