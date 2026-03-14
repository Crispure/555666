package com.hotelshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelshare.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
    
    @Select("SELECT * FROM PaymentRecord WHERE order_id = #{orderId}")
    PaymentRecord getByOrderId(@Param("orderId") Integer orderId);
    
    @Select("SELECT * FROM PaymentRecord WHERE payment_no = #{paymentNo}")
    PaymentRecord getByPaymentNo(@Param("paymentNo") String paymentNo);
}
