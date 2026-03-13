package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("UserTag")
public class UserTag {
    @TableId(type = IdType.AUTO)
    private Integer userTagId;
    private Integer userId;
    private Integer tagId;
    private Date createTime;
}