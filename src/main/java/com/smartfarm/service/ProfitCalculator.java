package com.smartfarm.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/** All money arithmetic lives here. */
public final class ProfitCalculator {
    private ProfitCalculator() { }

    public static BigDecimal orZero(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal total(Collection<BigDecimal> amounts) {
        return orZero(amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /** Positive result is a profit, negative is a loss. */
    public static BigDecimal profit(BigDecimal sales, BigDecimal expenses) {
        return orZero(sales).subtract(orZero(expenses));
    }
}
