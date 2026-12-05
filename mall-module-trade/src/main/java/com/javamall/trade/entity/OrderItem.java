package com.javamall.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("oms_order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long spuId;
    private Long skuId;
    private String spuTitle;
    private String specLabel;
    private String skuCode;
    private String imageUrl;
    private Long officialPrice;
    private Long unitPrice;
    private Integer qty;
    private Long totalAmount;
    private Long discountAmount;
    private Long payAmount;
    private Long refundedAmount;
    private String afterSaleStatus; // NONE, PENDING, REFUNDED

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getSpuId() { return spuId; }
    public void setSpuId(Long spuId) { this.spuId = spuId; }
    public Long getSkuId() { return skuId; }
    public void setSkuId(Long skuId) { this.skuId = skuId; }
    public String getSpuTitle() { return spuTitle; }
    public void setSpuTitle(String spuTitle) { this.spuTitle = spuTitle; }
    public String getSpecLabel() { return specLabel; }
    public void setSpecLabel(String specLabel) { this.specLabel = specLabel; }
    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Long getOfficialPrice() { return officialPrice; }
    public void setOfficialPrice(Long officialPrice) { this.officialPrice = officialPrice; }
    public Long getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Long unitPrice) { this.unitPrice = unitPrice; }
    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }
    public Long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Long totalAmount) { this.totalAmount = totalAmount; }
    public Long getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Long discountAmount) { this.discountAmount = discountAmount; }
    public Long getPayAmount() { return payAmount; }
    public void setPayAmount(Long payAmount) { this.payAmount = payAmount; }
    public Long getRefundedAmount() { return refundedAmount; }
    public void setRefundedAmount(Long refundedAmount) { this.refundedAmount = refundedAmount; }
    public String getAfterSaleStatus() { return afterSaleStatus; }
    public void setAfterSaleStatus(String afterSaleStatus) { this.afterSaleStatus = afterSaleStatus; }
}
