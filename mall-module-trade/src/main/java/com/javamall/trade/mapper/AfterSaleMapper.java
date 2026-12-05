package com.javamall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.trade.entity.AfterSale;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;

@Mapper
public interface AfterSaleMapper extends BaseMapper<AfterSale> {
    @Update("UPDATE oms_after_sale SET status = #{nextStatus}, handled_at = #{handledAt} WHERE id = #{id} AND status = 'PENDING'")
    int transitionStatusCas(@Param("id") Long id, @Param("nextStatus") String nextStatus, @Param("handledAt") OffsetDateTime handledAt);
}
