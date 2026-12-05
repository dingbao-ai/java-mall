package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.entity.AfterSale;
import com.javamall.trade.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@SecurityRequirement(name = "bearerAuth")
@RestController
public class TradeController {
    private final TradeService tradeService;
    private final TokenService tokenService;

    public TradeController(TradeService tradeService, TokenService tokenService) {
        this.tradeService = tradeService;
        this.tokenService = tokenService;
    }

    public record PreviewReq(List<TradeService.BuyItemInput> items, Long userCouponId) {}
    public record CreateOrderReq(List<TradeService.BuyItemInput> items, Long addressId, Long userCouponId, String confirmToken, String remark, Boolean fromCart) {}
    public record MockPayReq(String channel) {}
    public record AfterSaleReq(Long orderItemId, String type, String reason) {}
    public record ShipReq(String expressCompany, String expressNo) {}
    public record HandleAfterSaleReq(boolean approve) {}

    @Operation(tags = {"Orders & Payment"}, summary = "Preview order pricing & issue confirmToken", description = "Zero-trust server-side pricing calculation. Proportionally allocates voucher discount down to the exact cent (with tail-cent reconciliation) and issues a single-use Redis confirmToken.")
    @PostMapping("/api/v1/orders/preview")
    public Result<TradeService.PreviewResult> preview(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody PreviewReq req) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.preview(user.memberId(), req.items(), req.userCouponId()));
    }

    @Operation(tags = {"Orders & Payment"}, summary = "Create order & atomically lock stock", description = "Consumes confirmToken atomically (anti-duplicate submission), locks SKU inventory via anti-oversell SQL, freezes item/address snapshots, and reserves stock for 30 minutes.")
    @PostMapping("/api/v1/orders")
    public Result<TradeService.OrderView> createOrder(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody CreateOrderReq req) {
        var user = tokenService.requireMember(auth);
        boolean fromCart = req.fromCart() != null ? req.fromCart() : (req.items() == null || req.items().isEmpty());
        return Result.ok(tradeService.createOrder(
                user.memberId(), req.items(), req.addressId(), req.userCouponId(), req.confirmToken(), req.remark(), fromCart
        ));
    }

    @Operation(tags = {"Orders & Payment"}, summary = "List my orders", description = "Returns the member's orders with frozen line items. Filter by status: ALL | PENDING_PAY | PAID | SHIPPED | RECEIVED | CLOSED.")
    @GetMapping("/api/v1/orders")
    public Result<List<TradeService.OrderView>> myOrders(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Optional status filter: ALL | PENDING_PAY | PAID | SHIPPED | RECEIVED | CLOSED") @RequestParam(required = false) String status) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.listMyOrders(user.memberId(), status));
    }

    @Operation(tags = {"Orders & Payment"}, summary = "Simulate sandbox payment (idempotent)", description = "Marks a PENDING_PAY order as PAID via CAS transition, converts locked stock into real deducted stock, and records a PayRecord. Safe to retry idempotently.")
    @PostMapping("/api/v1/payments/mock-pay/{orderNo}")
    public Result<TradeService.OrderView> mockPay(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Order number (e.g. JM2026...)") @PathVariable String orderNo,
            @RequestBody(required = false) MockPayReq req) {
        var user = tokenService.requireMember(auth);
        String channel = req != null ? req.channel() : "MOCK_ALIPAY";
        return Result.ok(tradeService.mockPay(user.memberId(), orderNo, channel));
    }

    @Operation(tags = {"Orders & Payment"}, summary = "Cancel unpaid order", description = "Closes a PENDING_PAY order via CAS and immediately releases locked SKU stock and any bound user coupon.")
    @PostMapping("/api/v1/orders/{orderNo}/cancel")
    public Result<TradeService.OrderView> cancelOrder(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Order number") @PathVariable String orderNo) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.cancelOrder(user.memberId(), orderNo));
    }

    @Operation(tags = {"Orders & Payment"}, summary = "Confirm order delivery", description = "Transitions a SHIPPED order to RECEIVED.")
    @PostMapping("/api/v1/orders/{orderNo}/confirm-receive")
    public Result<TradeService.OrderView> confirmReceive(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Order number") @PathVariable String orderNo) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.confirmReceive(user.memberId(), orderNo));
    }

    @Operation(tags = {"Orders & Payment"}, summary = "Buy again (add order SKUs to bag)", description = "Re-adds all line items from a historical order back into the member's shopping bag.")
    @PostMapping("/api/v1/orders/{orderNo}/buy-again")
    public Result<Void> buyAgain(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Order number") @PathVariable String orderNo) {
        var user = tokenService.requireMember(auth);
        tradeService.buyAgain(user.memberId(), orderNo);
        return Result.ok();
    }

    @Operation(tags = {"After-Sales"}, summary = "Apply for line-item refund", description = "Submits a refund request for a single order item. Refund amount is strictly bounded by the item's exact apportioned paid amount.")
    @PostMapping("/api/v1/after-sales")
    public Result<AfterSale> applyAfterSale(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody AfterSaleReq req) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.applyAfterSale(user.memberId(), req.orderItemId(), req.type(), req.reason()));
    }

    // === Admin Endpoints ===

    @Operation(tags = {"Merchant Admin"}, summary = "Get live GMV & order KPIs", description = "Returns cumulative paid GMV (cents), total orders, pending payments, orders awaiting shipment, and pending refunds.")
    @GetMapping("/admin-api/v1/dashboard")
    public Result<Map<String, Object>> adminDashboard(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminDashboardStats());
    }

    @Operation(tags = {"Merchant Admin"}, summary = "List all store orders", description = "Admin view of all customer orders across the store with optional status filter.")
    @GetMapping("/admin-api/v1/orders")
    public Result<List<TradeService.OrderView>> adminOrders(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Optional status filter") @RequestParam(required = false) String status) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminListOrders(status));
    }

    @Operation(tags = {"Merchant Admin"}, summary = "Ship a paid order", description = "Transitions a PAID order to SHIPPED and assigns an express carrier and tracking number.")
    @PostMapping("/admin-api/v1/orders/{orderNo}/ship")
    public Result<TradeService.OrderView> adminShip(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Order number") @PathVariable String orderNo,
            @RequestBody(required = false) ShipReq req) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminShipOrder(
                orderNo,
                req != null ? req.expressCompany() : null,
                req != null ? req.expressNo() : null
        ));
    }

    @Operation(tags = {"Merchant Admin"}, summary = "List after-sale refund requests", description = "Admin view of all pending and processed refund applications.")
    @GetMapping("/admin-api/v1/after-sales")
    public Result<List<AfterSale>> adminAfterSales(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminListAfterSales());
    }

    @Operation(tags = {"Merchant Admin"}, summary = "Approve or reject refund", description = "Approving a refund marks the line item REFUNDED and restores SKU stock atomically.")
    @PostMapping("/admin-api/v1/after-sales/{id}/handle")
    public Result<AfterSale> adminHandleAfterSale(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "After-sale record ID") @PathVariable Long id,
            @RequestBody HandleAfterSaleReq req) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminHandleAfterSale(id, req.approve()));
    }
}
