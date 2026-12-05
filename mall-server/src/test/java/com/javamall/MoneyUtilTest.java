package com.javamall;

import com.javamall.common.util.MoneyUtil;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MoneyUtilTest {

    @Test
    void testAppleOfficialPlusTenPercentMarkup() {
        // iPhone 18 Pro official RMB 9,999.00 -> +10% = RMB 10,998.90 (1,099,890 cents)
        assertEquals(1_099_890L, MoneyUtil.applyMarkup(999_900L, 10));
        // iPhone Duo official RMB 15,999.00 -> +10% = RMB 17,598.90 (1,759,890 cents)
        assertEquals(1_759_890L, MoneyUtil.applyMarkup(1_599_900L, 10));
        // AirPods 5 official RMB 999.00 -> +10% = RMB 1,098.90 (109,890 cents)
        assertEquals(109_890L, MoneyUtil.applyMarkup(99_900L, 10));
    }

    @Test
    void testProportionalCouponAllocationWithTailReconciliation() {
        // Two items: 100.00 + 200.00 = 300.00, coupon 50.00 -> 16.66 + 33.34 = 50.00 exact!
        List<Long> allocated = MoneyUtil.allocateDiscount(List.of(10_000L, 20_000L), 5_000L);
        assertEquals(List.of(1_666L, 3_334L), allocated);
        assertEquals(5_000L, allocated.stream().mapToLong(Long::longValue).sum());
    }
}
