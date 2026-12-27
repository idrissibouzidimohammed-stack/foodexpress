package ma.ensam.foodexpress.contracts.dto;

import ma.ensam.foodexpress.contracts.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponseDto(
        Long paymentId,
        Long orderId,
        PaymentStatus status,
        BigDecimal totalAmount,
        BigDecimal commissionAmount,
        BigDecimal restaurantShare,
        BigDecimal courierShare,
        String providerReference,
        String message,
        Instant processedAt
) {
}
