package com.javamall.trade.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.trade.entity.MemberAddress;
import com.javamall.trade.service.MemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @PostMapping("/auth/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterReq req) {
        return Result.ok(memberService.register(req.username(), req.password(), req.nickname(), req.phone()));
    }

    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@RequestBody LoginReq req) {
        return Result.ok(memberService.login(req.username(), req.password()));
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.revokeToken(auth);
        return Result.ok();
    }

    @GetMapping("/member/me")
    public Result<Map<String, Object>> me(@RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(memberService.getProfile(user.memberId()));
    }

    @GetMapping("/member/addresses")
    public Result<List<MemberAddress>> addresses(@RequestHeader(value = "Authorization", required = false) String auth) {
        var user = tokenService.requireMember(auth);
        return Result.ok(memberService.listAddresses(user.memberId()));
    }

    @PostMapping("/member/addresses")
    public Result<MemberAddress> saveAddress(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody MemberAddress addr) {
        var user = tokenService.requireMember(auth);
        return Result.ok(memberService.saveAddress(user.memberId(), addr));
    }
}
