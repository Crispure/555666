package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("SharePost")
public class SharePost {
    @TableId(type = IdType.AUTO)
    private Integer postId;
    private Integer userId;
    private String title;
    private String content;
    private Integer hotelId;
    private Date checkInDate;
    private Date checkOutDate;
    private Integer genderRequirement;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String hotelName;
}