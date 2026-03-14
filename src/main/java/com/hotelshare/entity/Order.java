package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;
import java.math.BigDecimal;

@Data
@TableName("[Order]")
public class Order {
    @TableId(type = IdType.AUTO)
    private Integer orderId;
    private Integer userId;
    private Integer roomId;
    private Date checkInDate;
    private Date checkOutDate;
    private BigDecimal totalPrice;
    private Integer status;
    private String paymentMethod;
    private String paymentNo;
    private Date paymentTime;
    private Date refundTime;
    private String refundReason;
    private Date createTime;
    private Date updateTime;
}
