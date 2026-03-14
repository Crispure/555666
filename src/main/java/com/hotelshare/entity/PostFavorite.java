package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("PostFavorite")
public class PostFavorite {
    @TableId(type = IdType.AUTO)
    private Integer favoriteId;
    private Integer userId;
    private Integer postId;
    private Date createTime;
}
