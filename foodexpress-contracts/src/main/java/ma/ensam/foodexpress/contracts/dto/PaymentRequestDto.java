package ma.ensam.foodexpress.contracts.dto;

import ma.ensam.foodexpress.contracts.enums.PaymentMethod;
import ma.ensam.foodexpress.contracts.enums.PaymentStatus;
import ma.ensam.foodexpress.contracts.enums.RestaurantPlan;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentRequestDto(
        Long orderId,
        Long restaurantId,
        RestaurantPlan restaurantPlan,
        String clientId,
        Long courierId,
        BigDecimal subtotalAmount,
        BigDecimal deliveryFee,
        BigDecimal totalAmount,
        PaymentMethod method,
        String cardLast4,
        String cardToken
) {
}
