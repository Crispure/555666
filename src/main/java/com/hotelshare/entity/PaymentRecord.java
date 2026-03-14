package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;
import java.math.BigDecimal;

@Data
@TableName("PaymentRecord")
public class PaymentRecord {
    @TableId(type = IdType.AUTO)
    private Integer recordId;
    private Integer orderId;
    private Integer userId;
    private String paymentNo;
    private String paymentMethod;
    private BigDecimal amount;
    private Integer status;
    private String transactionId;
    private String failReason;
    private Date createTime;
    private Date updateTime;
}
