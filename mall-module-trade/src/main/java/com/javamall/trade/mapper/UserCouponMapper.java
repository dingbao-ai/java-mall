package com.javamall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.trade.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
    @Update("UPDATE mkt_user_coupon SET status = 'LOCKED', order_no = #{orderNo} WHERE id = #{id} AND member_id = #{memberId} AND status = 'UNUSED'")
    int lockCoupon(@Param("id") Long id, @Param("memberId") Long memberId, @Param("orderNo") String orderNo);

    @Update("UPDATE mkt_user_coupon SET status = 'USED' WHERE order_no = #{orderNo} AND status = 'LOCKED'")
    int markUsedByOrderNo(@Param("orderNo") String orderNo);

    @Update("UPDATE mkt_user_coupon SET status = 'UNUSED', order_no = NULL WHERE order_no = #{orderNo} AND status = 'LOCKED'")
    int releaseByOrderNo(@Param("orderNo") String orderNo);
}
