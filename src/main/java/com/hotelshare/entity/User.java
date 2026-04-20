package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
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
    
    @TableField(exist = false)
    private String bio;
    
    /**
     * 创建时间
     * 使用 @JsonFormat 注解格式化为完整的日期时间
     * timezone: 指定时区为东八区(北京时间)
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    
    @TableField(exist = false)
    private List<String> interestTags;
}
