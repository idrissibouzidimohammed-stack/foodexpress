package ma.ensam.foodexpress.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.ensam.foodexpress.contracts.enums.ClaimCategory;

import java.math.BigDecimal;
import java.time.Instant;

public record ClaimMessageDto(
        String claimRef,
        @NotNull Long orderId,
        @NotNull Long restaurantId,
        @NotBlank String clientId,
        @NotNull ClaimCategory category,
        @NotBlank String description,
        BigDecimal requestedRefundAmount,
        String correlationId,
        Instant createdAt
) {
}
