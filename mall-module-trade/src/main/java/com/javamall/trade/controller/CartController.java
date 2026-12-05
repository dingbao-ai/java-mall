package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.service.CartService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;
    private final TokenService tokenService;

    public CartController(CartService cartService, TokenService tokenService) {
        this.cartService = cartService;
        this.tokenService = tokenService;
    }

    public record AddCartReq(Long skuId, Integer qty) {}
    public record UpdateCartReq(Integer qty, Boolean checked) {}

    @GetMapping("/items")
    public Result<List<CartService.CartItemView>> list(@RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(cartService.listCart(user.memberId()));
    }

    @PostMapping("/items")
    public Result<List<CartService.CartItemView>> add(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody AddCartReq req) {
        var user = tokenService.requireMember(auth);
        cartService.addItem(user.memberId(), req.skuId(), req.qty() == null ? 1 : req.qty());
        return Result.ok(cartService.listCart(user.memberId()));
    }

    @PatchMapping("/items/{skuId}")
    public Result<List<CartService.CartItemView>> update(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long skuId,
            @RequestBody UpdateCartReq req) {
        var user = tokenService.requireMember(auth);
        cartService.updateItem(user.memberId(), skuId, req.qty(), req.checked());
        return Result.ok(cartService.listCart(user.memberId()));
    }

    @DeleteMapping("/items/{skuId}")
    public Result<List<CartService.CartItemView>> remove(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long skuId) {
        var user = tokenService.requireMember(auth);
        cartService.removeItem(user.memberId(), skuId);
        return Result.ok(cartService.listCart(user.memberId()));
    }
}
