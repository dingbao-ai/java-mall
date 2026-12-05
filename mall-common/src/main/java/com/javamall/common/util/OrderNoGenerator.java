package com.javamall.common.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Generates readable, sharding-friendly business numbers:
 * PREFIX(2) + yyyyMMddHHmmss(14) + RANDOM(4) + MEMBER_GENE(4)
 */
public final class OrderNoGenerator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RNG = new SecureRandom();

    private OrderNoGenerator() {}

    public static String next(String prefix, long memberId) {
        String ts = LocalDateTime.now(ZoneOffset.UTC).format(FMT);
        int rand = RNG.nextInt(10000);
        long gene = Math.abs(memberId) % 10000;
        return String.format("%s%s%04d%04d", prefix, ts, rand, gene);
    }
}
