package com.sporty.hometask.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Small helper to keep monetary rounding consistent across the domain. */
public final class Money {

    public static final int SCALE = 4;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Money() {
    }

    /** Returns {@code amount * percentage / 100}, rounded to {@link #SCALE} decimals. */
    public static BigDecimal percentageOf(BigDecimal amount, BigDecimal percentage) {
        return amount.multiply(percentage)
                .divide(HUNDRED, SCALE, RoundingMode.HALF_EVEN);
    }

    /** Rounds a monetary amount to {@link #SCALE} decimals. */
    public static BigDecimal scaled(BigDecimal amount) {
        return amount.setScale(SCALE, RoundingMode.HALF_EVEN);
    }
}
