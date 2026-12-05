package com.javamall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.auth.TokenService;
import com.javamall.common.exception.BizException;
import com.javamall.common.util.MoneyUtil;
import com.javamall.common.util.OrderNoGenerator;
import com.javamall.product.entity.Sku;
import com.javamall.product.entity.Spu;
import com.javamall.product.service.InventoryService;
import com.javamall.product.service.ProductService;
import com.javamall.trade.entity.*;
import com.javamall.trade.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TradeService {
    private static final Logger log = LoggerFactory.getLogger(TradeService.class);

    private final MallOrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PayRecordMapper payRecordMapper;
    private final AfterSaleMapper afterSaleMapper;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final CartService cartService;
    private final CouponService couponService;
    private final MemberService memberService;
    private final TokenService tokenService;

    public TradeService(
            MallOrderMapper orderMapper,
            OrderItemMapper orderItemMapper,
            PayRecordMapper payRecordMapper,
            AfterSaleMapper afterSaleMapper,
            ProductService productService,
            InventoryService inventoryService,
            CartService cartService,
            CouponService couponService,
            MemberService memberService,
            TokenService tokenService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.payRecordMapper = payRecordMapper;
        this.afterSaleMapper = afterSaleMapper;
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.cartService = cartService;
        this.couponService = couponService;
        this.memberService = memberService;
        this.tokenService = tokenService;
    }

    public record BuyItemInput(Long skuId, Integer qty) {}

    public record PreviewLine(
            Long skuId, Long spuId, String spuTitle, String specLabel, String skuCode, String imageUrl,
            Long officialPrice, Long unitPrice, Integer qty, Long subtotal, Long discountAmount, Long payAmount
    ) {}

    public record PreviewResult(
            List<PreviewLine> lines,
            Long totalAmount,
            Long discountAmount,
            Long freightAmount,
            Long payAmount,
            Long selectedCouponId,
            String confirmToken
    ) {}

    public record OrderView(MallOrder order, List<OrderItem> items, List<AfterSale> afterSales) {}

    /**
     * Zero-trust backend pricing preview with exact proportional coupon allocation
     * and one-time Redis confirmToken for order idempotency.
     */
    public PreviewResult preview(Long memberId, List<BuyItemInput> directItems, Long userCouponId) {
        List<BuyItemInput> resolvedItems = resolveBuyItems(memberId, directItems);
        if (resolvedItems.isEmpty()) {
            throw new BizException("请先选择要结算的商品");
        }
        List<Sku> skus = new ArrayList<>();
        List<Spu> spus = new ArrayList<>();
        List<Long> subtotals = new ArrayList<>();
        for (BuyItemInput bi : resolvedItems) {
            if (bi.qty() == null || bi.qty() <= 0 || bi.qty() > 20) {
                throw new BizException("商品数量需在 1~20 之间");
            }
            Sku sku = productService.getSkuOrThrow(bi.skuId());
            Spu spu = productService.getSpuOrThrow(sku.getSpuId());
            skus.add(sku);
            spus.add(spu);
            subtotals.add(sku.getPrice() * bi.qty());
        }

        long totalAmount = subtotals.stream().mapToLong(Long::longValue).sum();
        long discountAmount = couponService.calculateCouponDiscount(memberId, userCouponId, totalAmount);
        List<Long> allocatedDiscounts = MoneyUtil.allocateDiscount(subtotals, discountAmount);

        List<PreviewLine> lines = new ArrayList<>();
        for (int i = 0; i < resolvedItems.size(); i++) {
            Sku sku = skus.get(i);
            Spu spu = spus.get(i);
            int qty = resolvedItems.get(i).qty();
            long sub = subtotals.get(i);
            long disc = allocatedDiscounts.get(i);
            lines.add(new PreviewLine(
                    sku.getId(), spu.getId(), spu.getTitle(), sku.getSpecLabel(), sku.getSkuCode(),
                    sku.getImageUrl() != null ? sku.getImageUrl() : spu.getCoverImage(),
                    sku.getOfficialPrice(), sku.getPrice(), qty, sub, disc, sub - disc
            ));
        }

        long freightAmount = 0L; // Apple flagship launch: Free express shipping nationwide
        long payAmount = totalAmount - discountAmount + freightAmount;
        String confirmToken = tokenService.issueConfirmToken(memberId);
        return new PreviewResult(lines, totalAmount, discountAmount, freightAmount, payAmount, userCouponId, confirmToken);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView createOrder(Long memberId, List<BuyItemInput> directItems, Long addressId, Long userCouponId, String confirmToken, String remark, boolean fromCart) {
        if (!tokenService.consumeConfirmToken(memberId, confirmToken)) {
            throw new BizException(409, "订单已提交或结算页已过期，请刷新后重试");
        }
        Long pendingCount = orderMapper.selectCount(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getMemberId, memberId)
                .eq(MallOrder::getOrderStatus, "PENDING_PAY"));
        if (pendingCount != null && pendingCount >= 5) {
            throw new BizException(429, "您当前有过多待支付订单（上限 5 笔），请先支付或取消后再下单");
        }
        String safeRemark = remark != null ? remark.trim() : "";
        if (safeRemark.length() > 200) {
            throw new BizException("订单备注不能超过 200 个字符");
        }
        MemberAddress addr = memberService.getAddressOwned(memberId, addressId);
        PreviewResult calc = preview(memberId, directItems, userCouponId);

        String orderNo = OrderNoGenerator.next("JM", memberId);

        // 1. Lock coupon atomically
        couponService.lockForOrder(userCouponId, memberId, orderNo);

        // 2. Lock stock atomically for every SKU (sorted by skuId to prevent deadlocks)
        List<PreviewLine> sortedLines = calc.lines().stream()
                .sorted(Comparator.comparing(PreviewLine::skuId))
                .toList();
        for (PreviewLine line : sortedLines) {
            inventoryService.lockForOrder(orderNo, line.skuId(), line.qty(), line.spuTitle() + " " + line.specLabel());
        }

        // 3. Persist Order + frozen SKU snapshots
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setShopId(1L);
        order.setMemberId(memberId);
        order.setOrderStatus("PENDING_PAY");
        order.setTotalAmount(calc.totalAmount());
        order.setDiscountAmount(calc.discountAmount());
        order.setFreightAmount(calc.freightAmount());
        order.setPayAmount(calc.payAmount());
        order.setUserCouponId(userCouponId);
        order.setReceiverSnapshot(String.format("%s %s | %s%s%s %s",
                addr.getReceiverName(), addr.getReceiverPhone(),
                addr.getProvince(), addr.getCity(), addr.getDistrict(), addr.getDetailAddress()));
        order.setRemark(safeRemark);
        order.setExpireTime(OffsetDateTime.now().plusMinutes(30));
        order.setCreatedAt(OffsetDateTime.now());
        orderMapper.insert(order);

        List<OrderItem> savedItems = new ArrayList<>();
        for (PreviewLine line : calc.lines()) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            item.setSpuId(line.spuId());
            item.setSkuId(line.skuId());
            item.setSpuTitle(line.spuTitle());
            item.setSpecLabel(line.specLabel());
            item.setSkuCode(line.skuCode());
            item.setImageUrl(line.imageUrl());
            item.setOfficialPrice(line.officialPrice());
            item.setUnitPrice(line.unitPrice());
            item.setQty(line.qty());
            item.setTotalAmount(line.subtotal());
            item.setDiscountAmount(line.discountAmount());
            item.setPayAmount(line.payAmount());
            item.setRefundedAmount(0L);
            item.setAfterSaleStatus("NONE");
            orderItemMapper.insert(item);
            savedItems.add(item);
        }

        if (fromCart) {
            cartService.removeChecked(memberId, calc.lines().stream().map(PreviewLine::skuId).toList());
        }

        return new OrderView(order, savedItems, List.of());
    }

    /**
     * Idempotent mock payment callback: transitions PENDING_PAY -> PAID,
     * converts locked stock to deducted stock, redeems coupon, increments SPU sales.
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderView mockPay(Long memberId, String orderNo, String channel) {
        MallOrder order = getOrderByNoOwned(memberId, orderNo);
        if ("PAID".equals(order.getOrderStatus())) {
            return buildOrderView(order);
        }
        if (!"PENDING_PAY".equals(order.getOrderStatus())) {
            throw new BizException("当前订单状态不可支付：" + order.getOrderStatus());
        }
        if (order.getExpireTime() != null && order.getExpireTime().isBefore(OffsetDateTime.now())) {
            closeOrderInternal(order);
            throw new BizException("订单已超时关闭，请重新下单");
        }

        OffsetDateTime now = OffsetDateTime.now();
        int updated = orderMapper.markPaidCas(orderNo, now);
        if (updated == 1) {
            inventoryService.confirmDeductForOrder(orderNo);
            couponService.markUsedByOrderNo(orderNo);

            PayRecord pr = new PayRecord();
            pr.setPayNo(OrderNoGenerator.next("PY", memberId));
            pr.setOrderNo(orderNo);
            pr.setChannel(channel != null && !channel.isBlank() ? channel : "MOCK_ALIPAY");
            pr.setAmount(order.getPayAmount());
            pr.setStatus("SUCCESS");
            pr.setPaidAt(now);
            payRecordMapper.insert(pr);

            List<OrderItem> items = listOrderItems(order.getId());
            for (OrderItem it : items) {
                productService.incrementSpuSales(it.getSpuId(), it.getQty());
            }
        }
        return buildOrderView(orderMapper.selectById(order.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView cancelOrder(Long memberId, String orderNo) {
        MallOrder order = getOrderByNoOwned(memberId, orderNo);
        if (!"PENDING_PAY".equals(order.getOrderStatus())) {
            throw new BizException("仅待支付订单可直接取消");
        }
        closeOrderInternal(order);
        return buildOrderView(orderMapper.selectById(order.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView confirmReceive(Long memberId, String orderNo) {
        MallOrder order = getOrderByNoOwned(memberId, orderNo);
        int updated = orderMapper.markReceivedCas(orderNo, memberId, OffsetDateTime.now());
        if (updated == 0) {
            throw new BizException(409, "仅已发货订单可确认收货");
        }
        return buildOrderView(orderMapper.selectById(order.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void buyAgain(Long memberId, String orderNo) {
        MallOrder order = getOrderByNoOwned(memberId, orderNo);
        List<OrderItem> items = listOrderItems(order.getId());
        for (OrderItem it : items) {
            try {
                cartService.addItem(memberId, it.getSkuId(), it.getQty());
            } catch (BizException ignored) {
                // Skip out-of-stock SKUs
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public AfterSale applyAfterSale(Long memberId, Long orderItemId, String type, String reason) {
        OrderItem item = orderItemMapper.selectById(orderItemId);
        if (item == null) {
            throw new BizException(404, "订单项不存在");
        }
        MallOrder order = orderMapper.selectById(item.getOrderId());
        if (order == null || !order.getMemberId().equals(memberId)) {
            throw new BizException(403, "无权操作该订单");
        }
        if (!List.of("PAID", "SHIPPED", "RECEIVED").contains(order.getOrderStatus())) {
            throw new BizException("当前订单状态不可申请售后");
        }
        if (!"NONE".equals(item.getAfterSaleStatus())) {
            throw new BizException(409, "该商品已发起售后或已退款");
        }
        long refundable = item.getPayAmount() - (item.getRefundedAmount() == null ? 0L : item.getRefundedAmount());
        if (refundable <= 0) {
            throw new BizException("该商品无可退金额");
        }
        String safeReason = (reason != null && !reason.isBlank()) ? reason.trim() : "买家申请退款";
        if (safeReason.length() > 200) {
            throw new BizException("售后原因不能超过 200 个字符");
        }
        String safeType = "RETURN_REFUND".equalsIgnoreCase(type) ? "RETURN_REFUND" : "REFUND_ONLY";

        AfterSale as = new AfterSale();
        as.setAfterSaleNo(OrderNoGenerator.next("AS", memberId));
        as.setOrderId(order.getId());
        as.setOrderNo(order.getOrderNo());
        as.setOrderItemId(item.getId());
        as.setMemberId(memberId);
        as.setType(safeType);
        as.setApplyAmount(refundable);
        as.setReason(safeReason);
        as.setStatus("PENDING");
        as.setCreatedAt(OffsetDateTime.now());
        afterSaleMapper.insert(as);

        item.setAfterSaleStatus("PENDING");
        orderItemMapper.updateById(item);
        return as;
    }

    public List<OrderView> listMyOrders(Long memberId, String status) {
        LambdaQueryWrapper<MallOrder> qw = new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getMemberId, memberId)
                .orderByDesc(MallOrder::getId);
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            qw.eq(MallOrder::getOrderStatus, status);
        }
        return orderMapper.selectList(qw).stream().map(this::buildOrderView).toList();
    }

    // === Admin Operations ===

    public List<OrderView> adminListOrders(String status) {
        LambdaQueryWrapper<MallOrder> qw = new LambdaQueryWrapper<MallOrder>().orderByDesc(MallOrder::getId);
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            qw.eq(MallOrder::getOrderStatus, status);
        }
        return orderMapper.selectList(qw).stream().map(this::buildOrderView).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView adminShipOrder(String orderNo, String expressCompany, String expressNo) {
        MallOrder order = orderMapper.selectOne(new LambdaQueryWrapper<MallOrder>().eq(MallOrder::getOrderNo, orderNo));
        if (order == null) {
            throw new BizException(404, "订单不存在");
        }
        String company = (expressCompany != null && !expressCompany.isBlank()) ? expressCompany.trim() : "顺丰速运";
        String trackNo = (expressNo != null && !expressNo.isBlank()) ? expressNo.trim() : "SF" + System.currentTimeMillis();
        if (company.length() > 48 || trackNo.length() > 48) {
            throw new BizException("物流公司与单号长度不能超过 48 个字符");
        }
        int updated = orderMapper.markShippedCas(orderNo, company, trackNo, OffsetDateTime.now());
        if (updated == 0) {
            throw new BizException(409, "仅已支付待发货订单可发货");
        }
        return buildOrderView(orderMapper.selectById(order.getId()));
    }

    public List<AfterSale> adminListAfterSales() {
        return afterSaleMapper.selectList(new LambdaQueryWrapper<AfterSale>().orderByDesc(AfterSale::getId));
    }

    @Transactional(rollbackFor = Exception.class)
    public AfterSale adminHandleAfterSale(Long afterSaleId, boolean approve) {
        AfterSale as = afterSaleMapper.selectById(afterSaleId);
        if (as == null) {
            throw new BizException(404, "售后单不存在");
        }
        String nextStatus = approve ? "APPROVED" : "REJECTED";
        OffsetDateTime now = OffsetDateTime.now();
        int moved = afterSaleMapper.transitionStatusCas(afterSaleId, nextStatus, now);
        if (moved == 0) {
            throw new BizException(409, "该售后单已处理，请勿重复操作");
        }
        as.setStatus(nextStatus);
        as.setHandledAt(now);

        OrderItem item = orderItemMapper.selectById(as.getOrderItemId());
        if (approve) {
            item.setRefundedAmount(item.getPayAmount());
            item.setAfterSaleStatus("REFUNDED");
            orderItemMapper.updateById(item);
            inventoryService.restoreAfterRefund(item.getSkuId(), item.getQty());

            // If all items of this order are refunded, mark order CLOSED
            List<OrderItem> allItems = listOrderItems(as.getOrderId());
            boolean allRefunded = allItems.stream().allMatch(i -> "REFUNDED".equals(i.getAfterSaleStatus()));
            if (allRefunded) {
                MallOrder order = orderMapper.selectById(as.getOrderId());
                order.setOrderStatus("CLOSED");
                orderMapper.updateById(order);
            }
        } else {
            item.setAfterSaleStatus("NONE");
            orderItemMapper.updateById(item);
        }
        return as;
    }

    public Map<String, Object> adminDashboardStats() {
        List<MallOrder> allOrders = orderMapper.selectList(null);
        long gmvCents = allOrders.stream()
                .filter(o -> List.of("PAID", "SHIPPED", "RECEIVED").contains(o.getOrderStatus()))
                .mapToLong(MallOrder::getPayAmount)
                .sum();
        long pendingPayCount = allOrders.stream().filter(o -> "PENDING_PAY".equals(o.getOrderStatus())).count();
        long paidCount = allOrders.stream().filter(o -> "PAID".equals(o.getOrderStatus())).count();
        long shippedCount = allOrders.stream().filter(o -> "SHIPPED".equals(o.getOrderStatus())).count();
        long pendingRefunds = afterSaleMapper.selectCount(new LambdaQueryWrapper<AfterSale>().eq(AfterSale::getStatus, "PENDING"));
        return Map.of(
                "totalOrders", allOrders.size(),
                "gmvCents", gmvCents,
                "pendingPayCount", pendingPayCount,
                "toShipCount", paidCount,
                "shippedCount", shippedCount,
                "pendingRefundCount", pendingRefunds
        );
    }

    /**
     * Scheduled fallback closer for demo-lite profile: closes expired PENDING_PAY orders every 30s
     * and atomically releases locked stock & coupons.
     */
    @Scheduled(fixedDelay = 30000)
    public void closeExpiredOrders() {
        try {
            List<MallOrder> expired = orderMapper.selectList(
                    new LambdaQueryWrapper<MallOrder>()
                            .eq(MallOrder::getOrderStatus, "PENDING_PAY")
                            .lt(MallOrder::getExpireTime, OffsetDateTime.now())
            );
            for (MallOrder o : expired) {
                closeOrderInternal(o);
                log.info("Auto-closed expired order: {}", o.getOrderNo());
            }
        } catch (Exception e) {
            log.warn("Expired order scan error: {}", e.getMessage());
        }
    }

    private void closeOrderInternal(MallOrder order) {
        int moved = orderMapper.markClosedCas(order.getOrderNo());
        if (moved == 1) {
            inventoryService.releaseForOrder(order.getOrderNo());
            couponService.releaseByOrderNo(order.getOrderNo());
        }
    }

    private List<BuyItemInput> resolveBuyItems(Long memberId, List<BuyItemInput> directItems) {
        List<BuyItemInput> raw;
        if (directItems != null && !directItems.isEmpty()) {
            if (directItems.size() > 50) {
                throw new BizException("单笔订单最多包含 50 条商品明细");
            }
            raw = directItems;
        } else {
            raw = cartService.listCart(memberId).stream()
                    .filter(CartService.CartItemView::checked)
                    .map(c -> new BuyItemInput(c.skuId(), c.qty()))
                    .toList();
        }
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (BuyItemInput bi : raw) {
            if (bi == null || bi.skuId() == null) {
                throw new BizException("无效的商品 SKU");
            }
            if (bi.qty() == null || bi.qty() <= 0 || bi.qty() > 20) {
                throw new BizException("商品数量需在 1~20 之间");
            }
            int next = merged.getOrDefault(bi.skuId(), 0) + bi.qty();
            if (next > 20) {
                throw new BizException("单款商品限购 20 件");
            }
            merged.put(bi.skuId(), next);
        }
        if (merged.size() > 30) {
            throw new BizException("单笔订单最多支持 30 种不同规格商品");
        }
        return merged.entrySet().stream()
                .map(e -> new BuyItemInput(e.getKey(), e.getValue()))
                .toList();
    }

    private MallOrder getOrderByNoOwned(Long memberId, String orderNo) {
        MallOrder order = orderMapper.selectOne(new LambdaQueryWrapper<MallOrder>().eq(MallOrder::getOrderNo, orderNo));
        if (order == null || !order.getMemberId().equals(memberId)) {
            throw new BizException(404, "订单不存在");
        }
        return order;
    }

    private List<OrderItem> listOrderItems(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
    }

    private OrderView buildOrderView(MallOrder order) {
        List<OrderItem> items = listOrderItems(order.getId());
        List<AfterSale> afterSales = afterSaleMapper.selectList(
                new LambdaQueryWrapper<AfterSale>().eq(AfterSale::getOrderId, order.getId())
        );
        return new OrderView(order, items, afterSales);
    }
}
