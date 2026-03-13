package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("TravelNote")
public class TravelNote {
    @TableId(type = IdType.AUTO)
    private Integer noteId;
    private Integer userId;
    private String title;
    private String content;
    private String images;
    private Integer hotelId;
    private Integer orderId;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Date createTime;
    private Date updateTime;
}