package ma.ensam.foodexpress.contracts.events;

import java.time.Instant;
import java.util.Map;

/**
 * Envelope for all domain events published to JMS topic {@code foodexpress.topic.evenements}.
 */
public record DomainEvent(
        String eventId,
        String eventType,
        String sourceService,
        String aggregateId,
        String targetUserId,
        String correlationId,
        Instant occurredAt,
        Map<String, Object> payload
) {
}
