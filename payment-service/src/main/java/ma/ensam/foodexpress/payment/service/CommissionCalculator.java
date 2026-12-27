package ma.ensam.foodexpress.payment.service;

import ma.ensam.foodexpress.contracts.enums.PaymentMethod;
import ma.ensam.foodexpress.contracts.enums.RestaurantPlan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * RM-03 Commission Schedule ("barème"):
 * - Rate depends on restaurant subscription plan & payment method
 * - Monthly commission cap per restaurant: 1500 MAD (ESSENTIEL), 3000 MAD (PRO), 5000 MAD (PREMIUM)
 */
@Component
public class CommissionCalculator {

    public BigDecimal rateFor(RestaurantPlan plan, PaymentMethod method) {
        BigDecimal base = switch (plan) {
            case ESSENTIEL -> new BigDecimal("0.18");
            case PRO -> new BigDecimal("0.14");
            case PREMIUM -> new BigDecimal("0.10");
        };
        BigDecimal methodAdjustment = switch (method) {
            case CARTE -> new BigDecimal("0.02");
            case PORTEFEUILLE -> BigDecimal.ZERO;
            case ESPECES -> new BigDecimal("-0.01");
        };
        return base.add(methodAdjustment);
    }

    public BigDecimal monthlyCapFor(RestaurantPlan plan) {
        return switch (plan) {
            case ESSENTIEL -> new BigDecimal("1500.00");
            case PRO -> new BigDecimal("3000.00");
            case PREMIUM -> new BigDecimal("5000.00");
        };
    }

    public BigDecimal calculateCappedCommission(BigDecimal subtotal, RestaurantPlan plan,
                                                PaymentMethod method, BigDecimal accruedThisMonth) {
        BigDecimal raw = subtotal.multiply(rateFor(plan, method)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal cap = monthlyCapFor(plan);
        BigDecimal remaining = cap.subtract(accruedThisMonth).max(BigDecimal.ZERO);
        return raw.min(remaining);
    }
}
