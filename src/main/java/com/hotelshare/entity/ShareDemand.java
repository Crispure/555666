package com.hotelshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@TableName("ShareDemand")
public class ShareDemand {
    @TableId(type = IdType.AUTO)
    private Integer demandId;
    
    private Integer userId;
    private Integer hotelId;
    private Integer roomId;
    
    /**
     * 入住日期
     * 使用 @JsonFormat 注解解决时区问题
     * pattern: 指定日期格式为年-月-日
     * timezone: 指定时区为东八区(北京时间)
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date checkInDate;
    
    /**
     * 退房日期
     * 使用 @JsonFormat 注解解决时区问题
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date checkOutDate;
    
    private BigDecimal maxBudget;
    private Integer genderRequirement;
    private Integer status;
    private String remark;
    private Integer minPeople;
    private Integer maxPeople;
    private Integer currentPeople;
    
    /**
     * 创建时间
     * 使用 @JsonFormat 注解格式化为完整的日期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String hotelName;
    
    @TableField(exist = false)
    private String roomType;
    
    @TableField(exist = false)
    private String avatar;
    
    @TableField(exist = false)
    private Integer creditScore;
    
    @TableField(exist = false)
    private List<DemandParticipant> participants;
    
    @TableField(exist = false)
    private boolean joined;
    
    @TableField(exist = false)
    private String hotelImage;
    
    @TableField(exist = false)
    private String hotelAddress;
    
    @TableField(exist = false)
    private String hotelDescription;
    
    @TableField(exist = false)
    private BigDecimal roomPrice;
    
    @TableField(exist = false)
    private Integer roomMaxPeople;
    
    @TableField(exist = false)
    private String roomDescription;
    
    @TableField(exist = false)
    private String bio;
    
    @TableField(exist = false)
    private String tags;
    
    @TableField(exist = false)
    private List<String> tagList;
    
    public static final int STATUS_SEARCHING = 0;
    public static final int STATUS_MATCHED = 1;
    public static final int STATUS_CLOSED = 2;
    
    public static final int GENDER_ANY = 0;
    public static final int GENDER_MALE = 1;
    public static final int GENDER_FEMALE = 2;
    
    public String getStatusText() {
        switch (status) {
            case STATUS_SEARCHING: return "寻找中";
            case STATUS_MATCHED: return "已匹配";
            case STATUS_CLOSED: return "已关闭";
            default: return "未知";
        }
    }
    
    public String getGenderRequirementText() {
        switch (genderRequirement) {
            case GENDER_ANY: return "不限";
            case GENDER_MALE: return "男";
            case GENDER_FEMALE: return "女";
            default: return "不限";
        }
    }
    
    public boolean isFull() {
        return currentPeople != null && maxPeople != null && currentPeople >= maxPeople;
    }
    
    public boolean canJoin() {
        return status == STATUS_SEARCHING && !isFull();
    }
}
