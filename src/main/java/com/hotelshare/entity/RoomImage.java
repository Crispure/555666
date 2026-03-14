package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("RoomImage")
public class RoomImage {
    @TableId(type = IdType.AUTO)
    private Integer imageId;
    private Integer roomId;
    private String imageUrl;
    private String description;
    private Integer sortOrder;
    private Date createTime;
}
