package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.entity.MemberAddress;
import com.javamall.trade.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Auth & Member")
@RestController
@RequestMapping("/api/v1")
public class MemberController {
    private final MemberService memberService;
    private final TokenService tokenService;

    public MemberController(MemberService memberService, TokenService tokenService) {
        this.memberService = memberService;
        this.tokenService = tokenService;
    }

    public record RegisterReq(String username, String password, String nickname, String phone) {}
    public record LoginReq(String username, String password) {}

    @Operation(summary = "Register a new member account", description = "Creates a new member with BCrypt password hashing, provisions a default shipping address, and issues a Bearer session token.")
    @PostMapping("/auth/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterReq req) {
        return Result.ok(memberService.register(req.username(), req.password(), req.nickname(), req.phone()));
    }

    @Operation(summary = "Sign in and obtain Bearer token", description = "Authenticates credentials via BCrypt and returns a Redis-backed session token. Demo buyer: demo / Demo@2026. Admin password is configured privately via MALL_ADMIN_PASSWORD.")
    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@RequestBody LoginReq req) {
        return Result.ok(memberService.login(req.username(), req.password()));
    }

    @Operation(summary = "Sign out and revoke session token", description = "Invalidates the current Bearer token in Redis immediately.", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/auth/logout")
    public Result<Void> logout(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.revokeToken(auth);
        return Result.ok();
    }

    @Operation(summary = "Get current member profile", description = "Returns profile details and role of the authenticated member.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/member/me")
    public Result<Map<String, Object>> me(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(memberService.getProfile(user.memberId()));
    }

    @Operation(summary = "List member shipping addresses", description = "Returns all saved shipping addresses for the authenticated user, default address first.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/member/addresses")
    public Result<List<MemberAddress>> addresses(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(memberService.listAddresses(user.memberId()));
    }

    @Operation(summary = "Add or update shipping address", description = "Saves a shipping address for checkout receiver snapshot freezing.", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/member/addresses")
    public Result<MemberAddress> saveAddress(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody MemberAddress addr) {
        var user = tokenService.requireMember(auth);
        return Result.ok(memberService.saveAddress(user.memberId(), addr));
    }
}
