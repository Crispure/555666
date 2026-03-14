package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("PostShare")
public class PostShare {
    @TableId(type = IdType.AUTO)
    private Integer shareId;
    private Integer userId;
    private Integer postId;
    private String shareType;
    private Date createTime;
}
