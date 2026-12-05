package com.javamall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.product.entity.StockLockLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface StockLockLogMapper extends BaseMapper<StockLockLog> {
    @Update("UPDATE inv_stock_lock_log SET status = #{toStatus} WHERE order_no = #{orderNo} AND sku_id = #{skuId} AND status = #{fromStatus}")
    int transitionStatus(@Param("orderNo") String orderNo,
                         @Param("skuId") Long skuId,
                         @Param("fromStatus") String fromStatus,
                         @Param("toStatus") String toStatus);
}
