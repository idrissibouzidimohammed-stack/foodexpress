package ma.ensam.foodexpress.core.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import ma.ensam.foodexpress.contracts.enums.PaymentMethod;

import java.time.Instant;
import java.util.List;

public record CreateOrderRequestDto(
        @NotNull Long restaurantId,
        Long slotId,
        @NotEmpty List<OrderLineDto> lines,
        @NotNull PaymentMethod paymentMethod,
        String street,
        String city,
        String promoCode,
        Instant scheduledFor
) {
    public record OrderLineDto(@NotNull Long articleId, int quantity, String note) {}
}
