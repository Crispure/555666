package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;
import java.math.BigDecimal;

@Data
@TableName("RefundRecord")
public class RefundRecord {
    @TableId(type = IdType.AUTO)
    private Integer refundId;
    private Integer orderId;
    private Integer userId;
    private String refundNo;
    private BigDecimal refundAmount;
    private String refundReason;
    private Integer status;
    private String handlerId;
    private String handleResult;
    private Date createTime;
    private Date handleTime;
}
