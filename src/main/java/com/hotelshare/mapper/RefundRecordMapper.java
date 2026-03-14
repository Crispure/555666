package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.RefundRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RefundRecordMapper extends BaseMapper<RefundRecord> {
    
    @Select("SELECT * FROM RefundRecord WHERE order_id = #{orderId}")
    RefundRecord getByOrderId(@Param("orderId") Integer orderId);
}
