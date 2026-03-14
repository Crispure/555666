package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("RoomReview")
public class RoomReview {
    @TableId(type = IdType.AUTO)
    private Integer reviewId;
    private Integer roomId;
    private Integer userId;
    private Integer rating;
    private String content;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
