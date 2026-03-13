package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("[Comment]")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Integer commentId;
    
    @TableField("post_id")
    private Integer postId;
    
    @TableField("user_id")
    private Integer userId;
    
    private String content;
    
    @TableField("parent_id")
    private Integer parentId;
    
    @TableField("like_count")
    private Integer likeCount;
    
    @TableField("create_time")
    private Date createTime;
    
    @TableField(exist = false)
    private String username;
}
