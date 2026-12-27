package ma.ensam.foodexpress.core.ejb;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.Resource;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import ma.ensam.foodexpress.contracts.constants.MessagingConstants;
import ma.ensam.foodexpress.contracts.dto.ClaimMessageDto;
import ma.ensam.foodexpress.contracts.events.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Asynchronous JMS publisher to topic {@code evenements} and queue {@code reclamations}.
 * Uses persistent delivery mode (Section 7).
 */
@Stateless
public class EventPublisherBean {
    private static final Logger LOG = LoggerFactory.getLogger(EventPublisherBean.class);
    private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "java:/jms/topic/evenements")
    private Topic eventsTopic;

    @Resource(lookup = "java:/jms/queue/reclamations")
    private Queue claimsQueue;

    @Asynchronous
    public void publishEvent(String eventType, String aggregateId, String targetUserId,
                             String correlationId, Map<String, Object> payload) {
        try {
            DomainEvent event = new DomainEvent(
                    UUID.randomUUID().toString(),
                    eventType,
                    "foodexpress-core",
                    aggregateId,
                    targetUserId,
                    correlationId != null ? correlationId : UUID.randomUUID().toString(),
                    Instant.now(),
                    payload
            );
            String json = MAPPER.writeValueAsString(event);
            JMSProducer producer = jmsContext.createProducer().setDeliveryMode(DeliveryMode.PERSISTENT);
            producer.setProperty("eventType", eventType);
            producer.setProperty(MessagingConstants.HEADER_CORRELATION_ID, event.correlationId());
            producer.send(eventsTopic, json);
            LOG.info("{\"msg\":\"Published JMS event\",\"eventType\":\"{}\",\"aggregateId\":\"{}\",\"correlationId\":\"{}\"}",
                    eventType, aggregateId, event.correlationId());
        } catch (Exception ex) {
            LOG.error("Failed to publish JMS event type={} aggregateId={}", eventType, aggregateId, ex);
        }
    }

    @Asynchronous
    public void publishClaim(ClaimMessageDto claim) {
        try {
            String json = MAPPER.writeValueAsString(claim);
            jmsContext.createProducer()
                    .setDeliveryMode(DeliveryMode.PERSISTENT)
                    .setProperty(MessagingConstants.HEADER_CORRELATION_ID,
                            claim.correlationId() != null ? claim.correlationId() : UUID.randomUUID().toString())
                    .send(claimsQueue, json);
            LOG.info("Published claim {} to queue {}", claim.claimRef(), MessagingConstants.QUEUE_RECLAMATIONS);
        } catch (Exception ex) {
            LOG.error("Failed to enqueue claim {}", claim.claimRef(), ex);
        }
    }
}
