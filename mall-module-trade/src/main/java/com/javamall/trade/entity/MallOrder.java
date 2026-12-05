package com.javamall.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.OffsetDateTime;

@TableName("oms_order")
public class MallOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long shopId;
    private Long memberId;
    private String orderStatus; // PENDING_PAY, PAID, SHIPPED, RECEIVED, CLOSED
    private Long totalAmount;
    private Long discountAmount;
    private Long freightAmount;
    private Long payAmount;
    private Long userCouponId;
    private String receiverSnapshot;
    private String expressCompany;
    private String expressNo;
    private String remark;
    private OffsetDateTime expireTime;
    private OffsetDateTime payTime;
    private OffsetDateTime shipTime;
    private OffsetDateTime receiveTime;
    private OffsetDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getShopId() { return shopId; }
    public void setShopId(Long shopId) { this.shopId = shopId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public Long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Long totalAmount) { this.totalAmount = totalAmount; }
    public Long getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Long discountAmount) { this.discountAmount = discountAmount; }
    public Long getFreightAmount() { return freightAmount; }
    public void setFreightAmount(Long freightAmount) { this.freightAmount = freightAmount; }
    public Long getPayAmount() { return payAmount; }
    public void setPayAmount(Long payAmount) { this.payAmount = payAmount; }
    public Long getUserCouponId() { return userCouponId; }
    public void setUserCouponId(Long userCouponId) { this.userCouponId = userCouponId; }
    public String getReceiverSnapshot() { return receiverSnapshot; }
    public void setReceiverSnapshot(String receiverSnapshot) { this.receiverSnapshot = receiverSnapshot; }
    public String getExpressCompany() { return expressCompany; }
    public void setExpressCompany(String expressCompany) { this.expressCompany = expressCompany; }
    public String getExpressNo() { return expressNo; }
    public void setExpressNo(String expressNo) { this.expressNo = expressNo; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public OffsetDateTime getExpireTime() { return expireTime; }
    public void setExpireTime(OffsetDateTime expireTime) { this.expireTime = expireTime; }
    public OffsetDateTime getPayTime() { return payTime; }
    public void setPayTime(OffsetDateTime payTime) { this.payTime = payTime; }
    public OffsetDateTime getShipTime() { return shipTime; }
    public void setShipTime(OffsetDateTime shipTime) { this.shipTime = shipTime; }
    public OffsetDateTime getReceiveTime() { return receiveTime; }
    public void setReceiveTime(OffsetDateTime receiveTime) { this.receiveTime = receiveTime; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
