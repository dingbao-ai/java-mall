package com.javamall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.trade.entity.CouponTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CouponTemplateMapper extends BaseMapper<CouponTemplate> {
    @Update("UPDATE mkt_coupon_template SET claimed_count = claimed_count + 1 WHERE id = #{id} AND claimed_count < total_count AND status = 'ACTIVE'")
    int incrementClaimed(@Param("id") Long id);
}
