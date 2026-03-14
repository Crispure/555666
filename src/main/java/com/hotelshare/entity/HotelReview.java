package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("HotelReview")
public class HotelReview {
    @TableId(type = IdType.AUTO)
    private Integer reviewId;
    private Integer hotelId;
    private Integer userId;
    private Integer rating;
    private String content;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
