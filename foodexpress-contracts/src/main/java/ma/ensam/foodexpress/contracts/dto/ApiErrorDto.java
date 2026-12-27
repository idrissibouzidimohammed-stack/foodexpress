package ma.ensam.foodexpress.contracts.dto;

import java.time.Instant;

public record ApiErrorDto(
        int status,
        String error,
        String message,
        String path,
        String correlationId,
        Instant timestamp
) {
}
