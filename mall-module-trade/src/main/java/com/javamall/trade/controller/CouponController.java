package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.entity.CouponTemplate;
import com.javamall.trade.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Coupons")
@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {
    private final CouponService couponService;
    private final TokenService tokenService;

    public CouponController(CouponService couponService, TokenService tokenService) {
        this.couponService = couponService;
        this.tokenService = tokenService;
    }

    @Operation(summary = "List active voucher templates", description = "Returns all active launch voucher templates with minimum spend thresholds and discount amounts (in cents).")
    @GetMapping("/templates")
    public Result<List<CouponTemplate>> templates() {
        return Result.ok(couponService.listActiveTemplates());
    }

    @Operation(summary = "Claim a voucher", description = "Atomically decrements voucher quota and issues a user coupon (idempotent per template per user).", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/claim/{templateId}")
    public Result<CouponService.UserCouponView> claim(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "Coupon template ID (1, 2, or 3)") @PathVariable Long templateId) {
        var user = tokenService.requireMember(auth);
        return Result.ok(couponService.claim(user.memberId(), templateId));
    }

    @Operation(summary = "List my claimed vouchers", description = "Returns all claimed vouchers for the authenticated member along with UNUSED / USED status.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/mine")
    public Result<List<CouponService.UserCouponView>> mine(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(couponService.listMyCoupons(user.memberId()));
    }
}
