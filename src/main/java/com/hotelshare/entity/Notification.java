package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("Notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Integer notificationId;
    private Integer userId;
    private Integer type;
    private String title;
    private String content;
    private Integer relatedId;
    private Integer isRead;
    private Date createTime;
    
    public static final int TYPE_SYSTEM = 0;
    public static final int TYPE_MATCH = 1;
    public static final int TYPE_ORDER = 2;
    public static final int TYPE_CREDIT = 3;
}
