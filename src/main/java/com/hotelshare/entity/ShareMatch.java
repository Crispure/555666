package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ShareMatch")
public class ShareMatch {
    @TableId(type = IdType.AUTO)
    private Integer matchId;
    private Integer requestId;
    private Integer userId;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}