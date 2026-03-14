package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ContactRequest")
public class ContactRequest {
    @TableId(type = IdType.AUTO)
    private Integer contactId;
    private Integer requestId;
    private Integer userId;
    private String message;
    private String contactInfo;
    private String contactInfoEncrypted;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
