package ma.ensam.foodexpress.contracts.constants;

/**
 * Shared JMS destination names and HTTP header constants.
 */
public final class MessagingConstants {
    public static final String QUEUE_RECLAMATIONS = "foodexpress.queue.reclamations";
    public static final String QUEUE_DLQ = "foodexpress.queue.dlq";
    public static final String TOPIC_EVENEMENTS = "foodexpress.topic.evenements";
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String HEADER_USER_ROLE = "X-User-Role";

    private MessagingConstants() {
    }
}
