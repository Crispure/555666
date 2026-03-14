package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("UserCredit")
public class UserCredit {
    @TableId(type = IdType.AUTO)
    private Integer creditId;
    private Integer userId;
    private Integer totalCredit;
    private Integer positiveCount;
    private Integer negativeCount;
    private Date updateTime;
}
