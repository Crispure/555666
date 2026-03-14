package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@TableName("[User]")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer userId;
    private String username;
    private String password;
    private String phone;
    private String email;
    private Character gender;
    private Integer age;
    private String avatar;
    private Integer role;
    private Integer status;
    private Integer creditScore;
    private Date createTime;
    private Date updateTime;
    
    @TableField(exist = false)
    private List<String> interestTags;
}