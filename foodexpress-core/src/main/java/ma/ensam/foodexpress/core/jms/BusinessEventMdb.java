package ma.ensam.foodexpress.core.jms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.contracts.events.DomainEvent;
import ma.ensam.foodexpress.core.domain.DeliveryZone;
import ma.ensam.foodexpress.core.domain.Restaurant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * MDB listening on JMS topic {@code evenements} to react to microservice events:
 * - RESTAURANT_SUSPENDED_HYGIENE (RM-05 from support-service)
 * - ZONE_SURGE_ALERT / ZONE_SURGE_CLEARED (RM-04 from courier-service)
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic"),
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/evenements"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "coreEventsSub"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "foodexpress-core")
})
public class BusinessEventMdb implements MessageListener {
    private static final Logger LOG = LoggerFactory.getLogger(BusinessEventMdb.class);
    private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage text) {
                DomainEvent evt = MAPPER.readValue(text.getText(), DomainEvent.class);
                switch (evt.eventType()) {
                    case "RESTAURANT_SUSPENDED_HYGIENE" -> {
                        Long restaurantId = Long.valueOf(evt.aggregateId());
                        Restaurant r = em.find(Restaurant.class, restaurantId);
                        if (r != null) {
                            r.setSuspended(true);
                            r.setSuspensionReason("RM-05: 3 reclamations d'hygiene en 7 jours");
                            LOG.warn("RM-05: Restaurant {} suspended automatically.", restaurantId);
                        }
                    }
                    case "ZONE_SURGE_ALERT" -> toggleZoneSurge(evt.aggregateId(), true);
                    case "ZONE_SURGE_CLEARED" -> toggleZoneSurge(evt.aggregateId(), false);
                    default -> LOG.debug("Ignored topic event type={}", evt.eventType());
                }
            }
        } catch (Exception ex) {
            LOG.error("Error processing JMS topic message", ex);
            throw new RuntimeException(ex); // allows broker retry -> DLQ
        }
    }

    private void toggleZoneSurge(String zoneCode, boolean surge) {
        em.createQuery("SELECT z FROM DeliveryZone z WHERE z.code = :code", DeliveryZone.class)
                .setParameter("code", zoneCode)
                .getResultStream()
                .findFirst()
                .ifPresent(z -> {
                    z.setSurgeActive(surge);
                    LOG.info("RM-04: Zone {} surgeActive={}", zoneCode, surge);
                });
    }
}
