package ma.ensam.foodexpress.contracts.dto;

import ma.ensam.foodexpress.contracts.enums.DeliveryStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record DeliveryAssignmentDto(
        Long deliveryId,
        Long orderId,
        Long courierId,
        String zoneCode,
        DeliveryStatus status,
        BigDecimal feeAmount,
        BigDecimal surgeMultiplier,
        double latitude,
        double longitude,
        Instant assignedAt,
        Instant promisedAt
) {
}
