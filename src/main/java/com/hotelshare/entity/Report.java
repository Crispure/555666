package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("Report")
public class Report {
    @TableId(type = IdType.AUTO)
    private Integer reportId;
    private Integer reporterId;
    private Integer reportedUserId;
    private Integer reportType;
    private Integer relatedId;
    private Integer reason;
    private String description;
    private Integer status;
    private Integer handlerId;
    private String handleResult;
    private Date handleTime;
    private Date createTime;
}
