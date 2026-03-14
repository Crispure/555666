package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.sql.Date;
import java.util.List;

@Data
@TableName("SharePost")
public class SharePost {
    @TableId(type = IdType.AUTO)
    private Integer postId;
    
    private Integer demandId;
    private Integer userId;
    private Integer hotelId;
    private String title;
    private String content;
    private String images;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isTop;
    private Integer status;
    private Date checkInDate;
    private Date checkOutDate;
    private Integer genderRequirement;
    private Date createTime;
    private Date updateTime;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String avatar;
    
    @TableField(exist = false)
    private String hotelName;
    
    @TableField(exist = false)
    private ShareDemand demand;
    
    @TableField(exist = false)
    private List<String> imageList;
    
    @TableField(exist = false)
    private boolean liked;
    
    public static final int STATUS_NORMAL = 1;
    public static final int STATUS_HIDDEN = 0;
    public static final int STATUS_DELETED = -1;
    
    public List<String> getImageList() {
        if (images != null && !images.isEmpty()) {
            return List.of(images.split(","));
        }
        return List.of();
    }
}
