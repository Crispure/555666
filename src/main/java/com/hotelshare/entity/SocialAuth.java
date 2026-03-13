package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("SocialAuth")
public class SocialAuth {
    @TableId(type = IdType.AUTO)
    private Integer authId;
    private Integer userId;
    private Integer authType;
    private Integer authStatus;
    private String authInfo;
    private Date createTime;
    private Date updateTime;
}