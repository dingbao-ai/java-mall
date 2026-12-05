package com.javamall.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Exact integer-cent money calculation helpers.
 * All amounts are stored in RMB cents (1 yuan = 100 cents).
 */
public final class MoneyUtil {
    private MoneyUtil() {}

    /**
     * Calculate markup price from official price in cents.
     * Example: markupPercent = 10 => officialPrice * 1.10 rounded half-up to nearest cent.
     */
    public static long applyMarkup(long officialPriceCents, int markupPercent) {
        return BigDecimal.valueOf(officialPriceCents)
                .multiply(BigDecimal.valueOf(100 + markupPercent))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    /**
     * Proportionally allocate a total discount across item subtotals with exact last-item tail reconciliation.
     * Guarantees sum(result) == effectiveDiscount and 0 <= discount[i] <= subtotals[i].
     */
    public static List<Long> allocateDiscount(List<Long> itemSubtotals, long totalDiscount) {
        int n = itemSubtotals.size();
        List<Long> result = new ArrayList<>(n);
        if (n == 0) {
            return result;
        }
        long grandTotal = itemSubtotals.stream().mapToLong(Long::longValue).sum();
        if (grandTotal <= 0 || totalDiscount <= 0) {
            for (int i = 0; i < n; i++) {
                result.add(0L);
            }
            return result;
        }
        long effectiveDiscount = Math.min(totalDiscount, grandTotal);
        long allocated = 0L;
        for (int i = 0; i < n; i++) {
            long sub = itemSubtotals.get(i);
            long share;
            if (i == n - 1) {
                share = Math.min(sub, effectiveDiscount - allocated);
            } else {
                share = (effectiveDiscount * sub) / grandTotal;
                share = Math.min(sub, share);
            }
            result.add(share);
            allocated += share;
        }
        // Reconcile any leftover cent if the last item capped out
        long remaining = effectiveDiscount - allocated;
        for (int i = n - 2; i >= 0 && remaining > 0; i--) {
            long room = itemSubtotals.get(i) - result.get(i);
            long add = Math.min(room, remaining);
            result.set(i, result.get(i) + add);
            remaining -= add;
        }
        return result;
    }
}
