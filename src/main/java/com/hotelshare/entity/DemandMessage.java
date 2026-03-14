package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("DemandMessage")
public class DemandMessage {
    @TableId(type = IdType.AUTO)
    private Integer messageId;
    private Integer demandId;
    private Integer senderId;
    private Integer receiverId;
    private String content;
    private Integer isRead;
    private Date createTime;
    
    @TableField(exist = false)
    private String senderName;
    
    @TableField(exist = false)
    private String senderAvatar;
    
    @TableField(exist = false)
    private String receiverName;
    
    public static final int UNREAD = 0;
    public static final int READ = 1;
}
