package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.entity.CouponTemplate;
import com.javamall.trade.service.CouponService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {
    private final CouponService couponService;
    private final TokenService tokenService;

    public CouponController(CouponService couponService, TokenService tokenService) {
        this.couponService = couponService;
        this.tokenService = tokenService;
    }

    @GetMapping("/templates")
    public Result<List<CouponTemplate>> templates() {
        return Result.ok(couponService.listActiveTemplates());
    }

    @PostMapping("/claim/{templateId}")
    public Result<CouponService.UserCouponView> claim(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long templateId) {
        var user = tokenService.requireMember(auth);
        return Result.ok(couponService.claim(user.memberId(), templateId));
    }

    @GetMapping("/mine")
    public Result<List<CouponService.UserCouponView>> mine(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(couponService.listMyCoupons(user.memberId()));
    }
}
