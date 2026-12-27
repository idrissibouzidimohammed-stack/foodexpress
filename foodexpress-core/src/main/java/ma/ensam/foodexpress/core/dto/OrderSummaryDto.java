package ma.ensam.foodexpress.core.dto;

import ma.ensam.foodexpress.contracts.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Role-aware DTO ensuring sensitive client fields are omitted for COMPTABLE/LIVREUR (S-08).
 */
public record OrderSummaryDto(
        Long id,
        String orderNumber,
        Long restaurantId,
        String restaurantName,
        String clientEmail,
        String deliveryStreet,
        String deliveryPhone,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal deliveryFee,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        boolean paid,
        String allergenBlockReason,
        String substitutionJustification,
        Instant paymentDeadline,
        Instant promisedAt,
        Instant createdAt
) {}
