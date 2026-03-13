package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ShareRequest")
public class ShareRequest {
    @TableId(type = IdType.AUTO)
    private Integer requestId;
    private Integer userId;
    private Integer roomId;
    private Date checkInDate;
    private Date checkOutDate;
    private Integer genderRequirement;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}