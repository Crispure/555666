package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("InterestTag")
public class InterestTag {
    @TableId(type = IdType.AUTO)
    private Integer tagId;
    private String tagName;
    private Date createTime;
}