package com.javamall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.auth.TokenService;
import com.javamall.common.exception.BizException;
import com.javamall.trade.entity.Member;
import com.javamall.trade.entity.MemberAddress;
import com.javamall.trade.mapper.MemberAddressMapper;
import com.javamall.trade.mapper.MemberMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class MemberService {
    private static final Logger log = LoggerFactory.getLogger(MemberService.class);
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.-]{3,32}$");
    private static final int MAX_ADDRESSES_PER_MEMBER = 20;

    private final MemberMapper memberMapper;
    private final MemberAddressMapper addressMapper;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${mall.security.admin-username:admin}")
    private String adminUsername;

    @Value("${mall.security.admin-password:}")
    private String adminPassword;

    @Value("${mall.security.demo-buyer-enabled:true}")
    private boolean demoBuyerEnabled;

    public MemberService(MemberMapper memberMapper, MemberAddressMapper addressMapper, TokenService tokenService) {
        this.memberMapper = memberMapper;
        this.addressMapper = addressMapper;
        this.tokenService = tokenService;
    }

    /**
     * Initialize demo buyer (when enabled) and sync admin credentials strictly from environment config.
     * Never hardcodes a production admin password in source code.
     */
    @PostConstruct
    public void initAccounts() {
        if (demoBuyerEnabled) {
            ensureAccount("demo", "Demo@2026", "果粉体验官", "13800138000", "MEMBER", false);
        }
        if (adminPassword != null && !adminPassword.isBlank()) {
            String u = (adminUsername == null || adminUsername.isBlank()) ? "admin" : adminUsername.trim().toLowerCase();
            ensureAccount(u, adminPassword, "商城运营官", "13900139000", "ADMIN", true);
            log.info("Admin account '{}' synchronized from environment variable MALL_ADMIN_PASSWORD.", u);
        } else {
            log.warn("MALL_ADMIN_PASSWORD is not set — skipping admin account bootstrap/rotation. Set MALL_ADMIN_PASSWORD in your private env file to enable admin login.");
        }
    }

    private void ensureAccount(String username, String rawPassword, String nickname, String phone, String role, boolean syncPassword) {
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
            } else if (syncPassword && !passwordEncoder.matches(rawPassword, existing.getPasswordHash())) {
                existing.setPasswordHash(passwordEncoder.encode(rawPassword));
                existing.setRole(role);
                memberMapper.updateById(existing);
            }
        } catch (Exception ignored) {
            // Skipped when running slice unit tests without DB
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> register(String username, String password, String nickname, String phone) {
        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new BizException("用户名需为 3~32 位字母、数字、下划线、点或短横线");
        }
        if (password == null || password.length() < 6 || password.length() > 72) {
            throw new BizException("密码长度需在 6~72 位之间");
        }
        String u = username.trim().toLowerCase();
        String nick = (nickname != null && !nickname.isBlank()) ? nickname.trim() : u;
        if (nick.length() > 40) {
            throw new BizException("昵称不能超过 40 个字符");
        }
        String ph = phone != null ? phone.trim() : "";
        if (ph.length() > 24) {
            throw new BizException("手机号不能超过 24 个字符");
        }

        Long exists = memberMapper.selectCount(new LambdaQueryWrapper<Member>().eq(Member::getUsername, u));
        if (exists != null && exists > 0) {
            throw new BizException(409, "该用户名已被注册");
        }
        Member m = new Member();
        m.setUsername(u);
        m.setPasswordHash(passwordEncoder.encode(password));
        m.setNickname(nick);
        m.setPhone(ph);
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
        if (username == null || password == null || username.isBlank() || password.length() > 72) {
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
        if (input == null
                || input.getReceiverName() == null || input.getReceiverName().isBlank()
                || input.getReceiverPhone() == null || input.getReceiverPhone().isBlank()
                || input.getDetailAddress() == null || input.getDetailAddress().isBlank()) {
            throw new BizException("请完整填写收货人、手机号与详细地址");
        }
        input.setReceiverName(trimMax(input.getReceiverName(), 48, "收货人姓名"));
        input.setReceiverPhone(trimMax(input.getReceiverPhone(), 24, "手机号"));
        input.setProvince(trimMax(input.getProvince() == null ? "" : input.getProvince(), 32, "省份"));
        input.setCity(trimMax(input.getCity() == null ? "" : input.getCity(), 32, "城市"));
        input.setDistrict(trimMax(input.getDistrict() == null ? "" : input.getDistrict(), 32, "区县"));
        input.setDetailAddress(trimMax(input.getDetailAddress(), 200, "详细地址"));

        input.setMemberId(memberId);
        List<MemberAddress> existing = listAddresses(memberId);
        if (input.getId() == null && existing.size() >= MAX_ADDRESSES_PER_MEMBER) {
            throw new BizException("最多保存 " + MAX_ADDRESSES_PER_MEMBER + " 个收货地址");
        }
        if (Boolean.TRUE.equals(input.getIsDefault())) {
            for (MemberAddress a : existing) {
                if (Boolean.TRUE.equals(a.getIsDefault())) {
                    a.setIsDefault(false);
                    addressMapper.updateById(a);
                }
            }
        }
        if (input.getId() == null) {
            if (input.getIsDefault() == null) {
                input.setIsDefault(existing.isEmpty());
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

    private String trimMax(String val, int maxLen, String label) {
        String s = val.trim();
        if (s.length() > maxLen) {
            throw new BizException(label + "不能超过 " + maxLen + " 个字符");
        }
        return s;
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
