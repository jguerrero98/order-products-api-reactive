package com.ibk.store.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class DiscountCalculator {
    private static final BigDecimal THRESHOLD = new BigDecimal("1000.00");
    private static final BigDecimal TEN_PERCENT = new BigDecimal("0.10");
    private static final BigDecimal FIVE_PERCENT = new BigDecimal("0.05");

    public Totals calculate(BigDecimal grossTotal, int distinctProducts) {
        BigDecimal discountRate = BigDecimal.ZERO;
        if (grossTotal.compareTo(THRESHOLD) > 0) {
            discountRate = discountRate.add(TEN_PERCENT);
        }
        if (distinctProducts > 5) {
            discountRate = discountRate.add(FIVE_PERCENT);
        }
        BigDecimal discount = grossTotal.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = grossTotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        return new Totals(grossTotal.setScale(2, RoundingMode.HALF_UP), discount, total, discountRate);
    }

    public record Totals(BigDecimal gross, BigDecimal discount, BigDecimal total, BigDecimal discountRate) { }
}
