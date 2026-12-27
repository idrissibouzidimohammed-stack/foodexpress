package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Schedule;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.contracts.enums.OrderStatus;
import ma.ensam.foodexpress.core.domain.Order;
import ma.ensam.foodexpress.core.domain.PreparationSlot;
import ma.ensam.foodexpress.core.domain.SlotWaitlistEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * RM-01 & F-10 @Schedule EJB timer:
 * - Cancels validated unpaid orders older than 15 minutes
 * - Frees preparation slot and offers it to the first client on waitlist (10 min window)
 * - Sends reminders for scheduled orders starting within 30 minutes
 */
@Stateless
public class OrderExpirationSchedulerBean {
    private static final Logger LOG = LoggerFactory.getLogger(OrderExpirationSchedulerBean.class);

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @Inject
    private EventPublisherBean eventPublisher;

    @Schedule(minute = "*/1", hour = "*", persistent = false)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public int cancelExpiredUnpaidOrders() {
        Instant now = Instant.now();
        List<Order> expired = em.createNamedQuery("Order.findExpiredUnpaid", Order.class)
                .setParameter("status", OrderStatus.EN_ATTENTE_PAIEMENT)
                .setParameter("now", now)
                .getResultList();

        for (Order order : expired) {
            order.setStatus(OrderStatus.ANNULEE);
            PreparationSlot slot = order.getPreparationSlot();
            if (slot != null && slot.getReservedCount() > 0) {
                slot.setReservedCount(slot.getReservedCount() - 1);
                offerSlotToNextInWaitlist(slot, now);
            }
            eventPublisher.publishEvent("ORDER_AUTO_CANCELLED_RM01", String.valueOf(order.getId()),
                    order.getClientEmail(), null,
                    Map.of("orderNumber", order.getOrderNumber(), "reason", "PAYMENT_TIMEOUT_15MIN"));
        }
        if (!expired.isEmpty()) {
            LOG.info("RM-01 cancelled {} expired unpaid orders", expired.size());
        }
        advanceExpiredWaitlistOffers(now);
        sendScheduledReminders(now);
        return expired.size();
    }

    public void offerSlotToNextInWaitlist(PreparationSlot slot, Instant now) {
        for (SlotWaitlistEntry entry : slot.getWaitlist()) {
            if ("WAITING".equals(entry.getStatus())) {
                entry.setStatus("OFFERED");
                entry.setOfferedAt(now);
                entry.setOfferExpiresAt(now.plus(OrderServiceBean.WAITLIST_OFFER_WINDOW));
                eventPublisher.publishEvent("WAITLIST_SLOT_OFFERED", String.valueOf(slot.getId()),
                        entry.getClientEmail(), null,
                        Map.of("slotId", slot.getId() != null ? slot.getId() : 0L,
                                "expiresAt", entry.getOfferExpiresAt().toString()));
                return;
            }
        }
    }

    private void advanceExpiredWaitlistOffers(Instant now) {
        List<SlotWaitlistEntry> expiredOffers = em.createQuery(
                        "SELECT w FROM SlotWaitlistEntry w WHERE w.status = 'OFFERED' AND w.offerExpiresAt < :now",
                        SlotWaitlistEntry.class)
                .setParameter("now", now)
                .getResultList();
        for (SlotWaitlistEntry w : expiredOffers) {
            w.setStatus("EXPIRED");
            offerSlotToNextInWaitlist(w.getSlot(), now);
        }
    }

    private void sendScheduledReminders(Instant now) {
        List<Order> due = em.createNamedQuery("Order.findScheduledDueForReminder", Order.class)
                .setParameter("now", now)
                .setParameter("threshold", now.plus(Duration.ofMinutes(30)))
                .getResultList();
        for (Order o : due) {
            o.setReminderSent(true);
            eventPublisher.publishEvent("SCHEDULED_ORDER_REMINDER", String.valueOf(o.getId()),
                    o.getClientEmail(), null,
                    Map.of("orderNumber", o.getOrderNumber(), "scheduledFor", o.getScheduledFor().toString()));
        }
    }
}
