package com.javamall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.exception.BizException;
import com.javamall.trade.entity.CouponTemplate;
import com.javamall.trade.entity.UserCoupon;
import com.javamall.trade.mapper.CouponTemplateMapper;
import com.javamall.trade.mapper.UserCouponMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CouponService {
    private final CouponTemplateMapper templateMapper;
    private final UserCouponMapper userCouponMapper;

    public CouponService(CouponTemplateMapper templateMapper, UserCouponMapper userCouponMapper) {
        this.templateMapper = templateMapper;
        this.userCouponMapper = userCouponMapper;
    }

    public record UserCouponView(
            Long id,
            Long templateId,
            String name,
            String description,
            Long minThreshold,
            Long discountAmount,
            String status,
            OffsetDateTime validUntil
    ) {}

    public List<CouponTemplate> listActiveTemplates() {
        return templateMapper.selectList(
                new LambdaQueryWrapper<CouponTemplate>()
                        .eq(CouponTemplate::getStatus, "ACTIVE")
                        .orderByAsc(CouponTemplate::getMinThreshold)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public UserCouponView claim(Long memberId, Long templateId) {
        CouponTemplate tpl = templateMapper.selectById(templateId);
        if (tpl == null || !"ACTIVE".equals(tpl.getStatus())) {
            throw new BizException(404, "优惠券不存在或已下线");
        }
        Long owned = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getMemberId, memberId)
                        .eq(UserCoupon::getTemplateId, templateId)
        );
        if (owned != null && owned > 0) {
            throw new BizException(409, "您已领取过该优惠券");
        }
        int inc = templateMapper.incrementClaimed(templateId);
        if (inc == 0) {
            throw new BizException(409, "优惠券已被领完");
        }
        UserCoupon uc = new UserCoupon();
        uc.setMemberId(memberId);
        uc.setTemplateId(templateId);
        uc.setStatus("UNUSED");
        uc.setClaimedAt(OffsetDateTime.now());
        try {
            userCouponMapper.insert(uc);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new BizException(409, "您已领取过该优惠券");
        }
        return new UserCouponView(
                uc.getId(), tpl.getId(), tpl.getName(), tpl.getDescription(),
                tpl.getMinThreshold(), tpl.getDiscountAmount(), uc.getStatus(), tpl.getValidUntil()
        );
    }

    public List<UserCouponView> listMyCoupons(Long memberId) {
        List<UserCoupon> list = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getMemberId, memberId)
                        .orderByDesc(UserCoupon::getId)
        );
        if (list.isEmpty()) return List.of();
        Map<Long, CouponTemplate> tplMap = templateMapper.selectBatchIds(
                list.stream().map(UserCoupon::getTemplateId).distinct().toList()
        ).stream().collect(Collectors.toMap(CouponTemplate::getId, t -> t));

        return list.stream().map(uc -> {
            CouponTemplate tpl = tplMap.get(uc.getTemplateId());
            return new UserCouponView(
                    uc.getId(),
                    uc.getTemplateId(),
                    tpl != null ? tpl.getName() : "",
                    tpl != null ? tpl.getDescription() : "",
                    tpl != null ? tpl.getMinThreshold() : 0L,
                    tpl != null ? tpl.getDiscountAmount() : 0L,
                    uc.getStatus(),
                    tpl != null ? tpl.getValidUntil() : null
            );
        }).toList();
    }

    public long calculateCouponDiscount(Long memberId, Long userCouponId, long itemsTotalAmount) {
        if (userCouponId == null) return 0L;
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null || !uc.getMemberId().equals(memberId) || !"UNUSED".equals(uc.getStatus())) {
            throw new BizException("所选优惠券不可用");
        }
        CouponTemplate tpl = templateMapper.selectById(uc.getTemplateId());
        if (tpl == null) {
            throw new BizException("优惠券模板不存在");
        }
        if (tpl.getValidUntil() != null && tpl.getValidUntil().isBefore(OffsetDateTime.now())) {
            throw new BizException("优惠券已过期");
        }
        if (itemsTotalAmount < tpl.getMinThreshold()) {
            throw new BizException("订单金额未达到该优惠券满减门槛");
        }
        return tpl.getDiscountAmount();
    }

    public void lockForOrder(Long userCouponId, Long memberId, String orderNo) {
        if (userCouponId == null) return;
        int updated = userCouponMapper.lockCoupon(userCouponId, memberId, orderNo);
        if (updated == 0) {
            throw new BizException(409, "优惠券已被占用或已使用");
        }
    }

    public void markUsedByOrderNo(String orderNo) {
        userCouponMapper.markUsedByOrderNo(orderNo);
    }

    public void releaseByOrderNo(String orderNo) {
        userCouponMapper.releaseByOrderNo(orderNo);
    }
}
