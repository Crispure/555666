package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("DemandParticipant")
public class DemandParticipant {
    @TableId(type = IdType.AUTO)
    private Integer participantId;
    
    private Integer demandId;
    private Integer userId;
    private String remark;
    private Integer status;
    private Date joinTime;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String avatar;
    
    @TableField(exist = false)
    private Integer creditScore;
    
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_CONFIRMED = 1;
    public static final int STATUS_CANCELLED = 2;
    
    public String getStatusText() {
        switch (status) {
            case STATUS_PENDING: return "待确认";
            case STATUS_CONFIRMED: return "已确认";
            case STATUS_CANCELLED: return "已取消";
            default: return "未知";
        }
    }
}
