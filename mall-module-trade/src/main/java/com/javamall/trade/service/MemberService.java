package com.javamall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.auth.TokenService;
import com.javamall.common.exception.BizException;
import com.javamall.trade.entity.Member;
import com.javamall.trade.entity.MemberAddress;
import com.javamall.trade.mapper.MemberAddressMapper;
import com.javamall.trade.mapper.MemberMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class MemberService {
    private final MemberMapper memberMapper;
    private final MemberAddressMapper addressMapper;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public MemberService(MemberMapper memberMapper, MemberAddressMapper addressMapper, TokenService tokenService) {
        this.memberMapper = memberMapper;
        this.addressMapper = addressMapper;
        this.tokenService = tokenService;
    }

    /** Ensure demo accounts exist with valid BCrypt hashes on startup */
    @PostConstruct
    public void initDemoAccounts() {
        ensureAccount("demo", "Demo@2026", "果粉体验官", "13800138000", "MEMBER");
        ensureAccount("admin", "Admin@2026", "商城运营官", "13900139000", "ADMIN");
    }

    private void ensureAccount(String username, String rawPassword, String nickname, String phone, String role) {
        try {
            Member existing = memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getUsername, username));
            if (existing == null) {
                Member m = new Member();
                m.setUsername(username);
                m.setPasswordHash(passwordEncoder.encode(rawPassword));
                m.setNickname(nickname);
                m.setPhone(phone);
                m.setRole(role);
                m.setCreatedAt(OffsetDateTime.now());
                memberMapper.insert(m);

                MemberAddress addr = new MemberAddress();
                addr.setMemberId(m.getId());
                addr.setReceiverName(nickname);
                addr.setReceiverPhone(phone);
                addr.setProvince("上海市");
                addr.setCity("上海市");
                addr.setDistrict("浦东新区");
                addr.setDetailAddress("世纪大道 8 号国金中心 Apple 体验中心 18 层");
                addr.setIsDefault(true);
                addressMapper.insert(addr);
            }
        } catch (Exception ignored) {
            // Skipped when running slice unit tests without DB
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> register(String username, String password, String nickname, String phone) {
        if (username == null || username.trim().length() < 3) {
            throw new BizException("用户名至少 3 个字符");
        }
        if (password == null || password.length() < 6) {
            throw new BizException("密码至少 6 位");
        }
        String u = username.trim().toLowerCase();
        Long exists = memberMapper.selectCount(new LambdaQueryWrapper<Member>().eq(Member::getUsername, u));
        if (exists != null && exists > 0) {
            throw new BizException(409, "该用户名已被注册");
        }
        Member m = new Member();
        m.setUsername(u);
        m.setPasswordHash(passwordEncoder.encode(password));
        m.setNickname(nickname != null && !nickname.isBlank() ? nickname.trim() : u);
        m.setPhone(phone != null ? phone.trim() : "");
        m.setRole("MEMBER");
        m.setCreatedAt(OffsetDateTime.now());
        memberMapper.insert(m);

        MemberAddress addr = new MemberAddress();
        addr.setMemberId(m.getId());
        addr.setReceiverName(m.getNickname());
        addr.setReceiverPhone(m.getPhone().isEmpty() ? "13800000000" : m.getPhone());
        addr.setProvince("北京市");
        addr.setCity("北京市");
        addr.setDistrict("朝阳区");
        addr.setDetailAddress("三里屯太古里南区 1 号");
        addr.setIsDefault(true);
        addressMapper.insert(addr);

        String token = tokenService.createToken(m.getId(), m.getUsername(), m.getRole());
        return Map.of("token", token, "member", sanitize(m));
    }

    public Map<String, Object> login(String username, String password) {
        if (username == null || password == null) {
            throw new BizException("请输入用户名和密码");
        }
        Member m = memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getUsername, username.trim().toLowerCase()));
        if (m == null || !passwordEncoder.matches(password, m.getPasswordHash())) {
            throw new BizException(401, "用户名或密码错误");
        }
        String token = tokenService.createToken(m.getId(), m.getUsername(), m.getRole());
        return Map.of("token", token, "member", sanitize(m));
    }

    public Map<String, Object> getProfile(Long memberId) {
        Member m = memberMapper.selectById(memberId);
        if (m == null) {
            throw new BizException(404, "用户不存在");
        }
        return sanitize(m);
    }

    public List<MemberAddress> listAddresses(Long memberId) {
        return addressMapper.selectList(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId)
                        .orderByDesc(MemberAddress::getIsDefault)
                        .orderByDesc(MemberAddress::getId)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public MemberAddress saveAddress(Long memberId, MemberAddress input) {
        if (input.getReceiverName() == null || input.getReceiverName().isBlank()
                || input.getReceiverPhone() == null || input.getReceiverPhone().isBlank()
                || input.getDetailAddress() == null || input.getDetailAddress().isBlank()) {
            throw new BizException("请完整填写收货人、手机号与详细地址");
        }
        input.setMemberId(memberId);
        if (Boolean.TRUE.equals(input.getIsDefault())) {
            List<MemberAddress> existing = listAddresses(memberId);
            for (MemberAddress a : existing) {
                if (Boolean.TRUE.equals(a.getIsDefault())) {
                    a.setIsDefault(false);
                    addressMapper.updateById(a);
                }
            }
        }
        if (input.getId() == null) {
            if (input.getIsDefault() == null) {
                input.setIsDefault(listAddresses(memberId).isEmpty());
            }
            addressMapper.insert(input);
        } else {
            MemberAddress old = addressMapper.selectById(input.getId());
            if (old == null || !old.getMemberId().equals(memberId)) {
                throw new BizException(404, "地址不存在");
            }
            addressMapper.updateById(input);
        }
        return input;
    }

    public MemberAddress getAddressOwned(Long memberId, Long addressId) {
        MemberAddress addr = addressMapper.selectById(addressId);
        if (addr == null || !addr.getMemberId().equals(memberId)) {
            throw new BizException(404, "收货地址不存在");
        }
        return addr;
    }

    private Map<String, Object> sanitize(Member m) {
        return Map.of(
                "id", m.getId(),
                "username", m.getUsername(),
                "nickname", m.getNickname(),
                "phone", m.getPhone() == null ? "" : m.getPhone(),
                "role", m.getRole()
        );
    }
}
