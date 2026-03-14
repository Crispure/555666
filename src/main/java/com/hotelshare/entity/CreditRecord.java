package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("CreditRecord")
public class CreditRecord {
    @TableId(type = IdType.AUTO)
    private Integer recordId;
    private Integer userId;
    private Integer fromUserId;
    private Integer creditType;
    private Integer relatedType;
    private Integer relatedId;
    private String description;
    private Integer creditChange;
    private Date createTime;
}
