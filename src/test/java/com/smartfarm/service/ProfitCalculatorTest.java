package com.smartfarm.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProfitCalculatorTest {
    private static BigDecimal money(String v) {
        return new BigDecimal(v);
    }

    @Test
    void addsExpensesExactly() {
        assertThat(ProfitCalculator.total(List.of(money("0.10"), money("0.20")))).isEqualByComparingTo("0.30");
    }

    @Test
    void calculatesProfit() {
        assertThat(ProfitCalculator.profit(money("16000"), money("10000"))).isEqualByComparingTo("6000");
    }

    @Test
    void calculatesLoss() {
        assertThat(ProfitCalculator.profit(money("6500"), money("8000"))).isEqualByComparingTo("-1500");
    }

    @Test
    void treatsMissingTotalsAsZero() {
        assertThat(ProfitCalculator.profit(null, null)).isEqualByComparingTo("0");
    }
}
