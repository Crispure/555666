package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("HotelImage")
public class HotelImage {
    @TableId(type = IdType.AUTO)
    private Integer imageId;
    private Integer hotelId;
    private String imageUrl;
    private String description;
    private Integer sortOrder;
    private Date createTime;
}
