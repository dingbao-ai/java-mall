package com.javamall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.product.entity.Spu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SpuMapper extends BaseMapper<Spu> {
    @Update("UPDATE pms_spu SET sales_count = sales_count + #{qty} WHERE id = #{spuId}")
    int incrementSales(@Param("spuId") Long spuId, @Param("qty") int qty);

    @Update("UPDATE pms_spu SET min_price = (SELECT COALESCE(MIN(price), 0) FROM pms_sku WHERE spu_id = #{spuId} AND status = 'ON_SALE'), " +
            "official_min_price = (SELECT COALESCE(MIN(official_price), 0) FROM pms_sku WHERE spu_id = #{spuId} AND status = 'ON_SALE') " +
            "WHERE id = #{spuId}")
    int refreshMinPrices(@Param("spuId") Long spuId);
}
