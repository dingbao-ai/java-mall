package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.entity.AfterSale;
import com.javamall.trade.service.TradeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @PostMapping("/api/v1/orders/preview")
    public Result<TradeService.PreviewResult> preview(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody PreviewReq req) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.preview(user.memberId(), req.items(), req.userCouponId()));
    }

    @PostMapping("/api/v1/orders")
    public Result<TradeService.OrderView> createOrder(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody CreateOrderReq req) {
        var user = tokenService.requireMember(auth);
        boolean fromCart = req.fromCart() != null ? req.fromCart() : (req.items() == null || req.items().isEmpty());
        return Result.ok(tradeService.createOrder(
                user.memberId(), req.items(), req.addressId(), req.userCouponId(), req.confirmToken(), req.remark(), fromCart
        ));
    }

    @GetMapping("/api/v1/orders")
    public Result<List<TradeService.OrderView>> myOrders(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam(required = false) String status) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.listMyOrders(user.memberId(), status));
    }

    @PostMapping("/api/v1/payments/mock-pay/{orderNo}")
    public Result<TradeService.OrderView> mockPay(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable String orderNo,
            @RequestBody(required = false) MockPayReq req) {
        var user = tokenService.requireMember(auth);
        String channel = req != null ? req.channel() : "MOCK_ALIPAY";
        return Result.ok(tradeService.mockPay(user.memberId(), orderNo, channel));
    }

    @PostMapping("/api/v1/orders/{orderNo}/cancel")
    public Result<TradeService.OrderView> cancelOrder(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable String orderNo) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.cancelOrder(user.memberId(), orderNo));
    }

    @PostMapping("/api/v1/orders/{orderNo}/confirm-receive")
    public Result<TradeService.OrderView> confirmReceive(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable String orderNo) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.confirmReceive(user.memberId(), orderNo));
    }

    @PostMapping("/api/v1/orders/{orderNo}/buy-again")
    public Result<Void> buyAgain(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable String orderNo) {
        var user = tokenService.requireMember(auth);
        tradeService.buyAgain(user.memberId(), orderNo);
        return Result.ok();
    }

    @PostMapping("/api/v1/after-sales")
    public Result<AfterSale> applyAfterSale(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody AfterSaleReq req) {
        var user = tokenService.requireMember(auth);
        return Result.ok(tradeService.applyAfterSale(user.memberId(), req.orderItemId(), req.type(), req.reason()));
    }

    // === Admin Endpoints ===

    @GetMapping("/admin-api/v1/dashboard")
    public Result<Map<String, Object>> adminDashboard(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminDashboardStats());
    }

    @GetMapping("/admin-api/v1/orders")
    public Result<List<TradeService.OrderView>> adminOrders(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam(required = false) String status) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminListOrders(status));
    }

    @PostMapping("/admin-api/v1/orders/{orderNo}/ship")
    public Result<TradeService.OrderView> adminShip(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable String orderNo,
            @RequestBody(required = false) ShipReq req) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminShipOrder(
                orderNo,
                req != null ? req.expressCompany() : null,
                req != null ? req.expressNo() : null
        ));
    }

    @GetMapping("/admin-api/v1/after-sales")
    public Result<List<AfterSale>> adminAfterSales(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminListAfterSales());
    }

    @PostMapping("/admin-api/v1/after-sales/{id}/handle")
    public Result<AfterSale> adminHandleAfterSale(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long id,
            @RequestBody HandleAfterSaleReq req) {
        tokenService.requireAdmin(auth);
        return Result.ok(tradeService.adminHandleAfterSale(id, req.approve()));
    }
}
