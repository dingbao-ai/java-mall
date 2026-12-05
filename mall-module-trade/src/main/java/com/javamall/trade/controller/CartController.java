package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Shopping Bag")
@SecurityRequirement(name = "bearerAuth")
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

    @Operation(summary = "List shopping bag items", description = "Returns all items in the authenticated member's bag hydrated with live SKU pricing and stock.")
    @GetMapping("/items")
    public Result<List<CartService.CartItemView>> list(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(cartService.listCart(user.memberId()));
    }

    @Operation(summary = "Add SKU to shopping bag", description = "Adds a SKU (or increments quantity if already present) and returns the updated bag.")
    @PostMapping("/items")
    public Result<List<CartService.CartItemView>> add(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody AddCartReq req) {
        var user = tokenService.requireMember(auth);
        cartService.addItem(user.memberId(), req.skuId(), req.qty() == null ? 1 : req.qty());
        return Result.ok(cartService.listCart(user.memberId()));
    }

    @Operation(summary = "Update item quantity or selection", description = "Updates qty (setting qty <= 0 removes the item) or checked state for a SKU in the bag.")
    @PatchMapping("/items/{skuId}")
    public Result<List<CartService.CartItemView>> update(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "SKU ID") @PathVariable Long skuId,
            @RequestBody UpdateCartReq req) {
        var user = tokenService.requireMember(auth);
        cartService.updateItem(user.memberId(), skuId, req.qty(), req.checked());
        return Result.ok(cartService.listCart(user.memberId()));
    }

    @Operation(summary = "Remove SKU from shopping bag", description = "Removes the specified SKU from the member's shopping bag.")
    @DeleteMapping("/items/{skuId}")
    public Result<List<CartService.CartItemView>> remove(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "SKU ID") @PathVariable Long skuId) {
        var user = tokenService.requireMember(auth);
        cartService.removeItem(user.memberId(), skuId);
        return Result.ok(cartService.listCart(user.memberId()));
    }
}
