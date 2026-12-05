package com.javamall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.trade.entity.MallOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;

@Mapper
public interface MallOrderMapper extends BaseMapper<MallOrder> {
    @Update("UPDATE oms_order SET order_status = 'PAID', pay_time = #{payTime} WHERE order_no = #{orderNo} AND order_status = 'PENDING_PAY'")
    int markPaidCas(@Param("orderNo") String orderNo, @Param("payTime") OffsetDateTime payTime);

    @Update("UPDATE oms_order SET order_status = 'CLOSED' WHERE order_no = #{orderNo} AND order_status = 'PENDING_PAY'")
    int markClosedCas(@Param("orderNo") String orderNo);

    @Update("UPDATE oms_order SET order_status = 'SHIPPED', express_company = #{expressCompany}, express_no = #{expressNo}, ship_time = #{shipTime} WHERE order_no = #{orderNo} AND order_status = 'PAID'")
    int markShippedCas(@Param("orderNo") String orderNo, @Param("expressCompany") String expressCompany, @Param("expressNo") String expressNo, @Param("shipTime") OffsetDateTime shipTime);

    @Update("UPDATE oms_order SET order_status = 'RECEIVED', receive_time = #{receiveTime} WHERE order_no = #{orderNo} AND member_id = #{memberId} AND order_status = 'SHIPPED'")
    int markReceivedCas(@Param("orderNo") String orderNo, @Param("memberId") Long memberId, @Param("receiveTime") OffsetDateTime receiveTime);
}
