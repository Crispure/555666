package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;
import java.math.BigDecimal;

@Data
@TableName("Room")
public class Room {
    @TableId(type = IdType.AUTO)
    private Integer roomId;
    private Integer hotelId;
    private String roomType;
    private BigDecimal price;
    private Integer maxPeople;
    private Integer currentPeople;
    private Integer status;
    private String description;
    private Date createTime;
    private Date updateTime;
}