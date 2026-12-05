package com.javamall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javamall.product.entity.SkuStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SkuStockMapper extends BaseMapper<SkuStock> {

    /** Atomic anti-oversell lock: succeeds only when (total_stock - locked_stock) >= qty */
    @Update("UPDATE inv_sku_stock SET locked_stock = locked_stock + #{qty}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND (total_stock - locked_stock) >= #{qty}")
    int lockStock(@Param("skuId") Long skuId, @Param("qty") int qty);

    /** Convert locked stock to permanently deducted stock upon payment confirmation */
    @Update("UPDATE inv_sku_stock SET total_stock = total_stock - #{qty}, locked_stock = locked_stock - #{qty}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND locked_stock >= #{qty} AND total_stock >= #{qty}")
    int deductLockedStock(@Param("skuId") Long skuId, @Param("qty") int qty);

    /** Release locked stock on order cancellation / timeout */
    @Update("UPDATE inv_sku_stock SET locked_stock = locked_stock - #{qty}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND locked_stock >= #{qty}")
    int releaseLockedStock(@Param("skuId") Long skuId, @Param("qty") int qty);

    /** Restore total stock upon approved refund */
    @Update("UPDATE inv_sku_stock SET total_stock = total_stock + #{qty}, version = version + 1 WHERE sku_id = #{skuId}")
    int restoreStock(@Param("skuId") Long skuId, @Param("qty") int qty);
}
