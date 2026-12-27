package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.contracts.enums.OrderStatus;
import ma.ensam.foodexpress.core.domain.Order;
import ma.ensam.foodexpress.core.security.Audited;

import java.util.Map;

/**
 * F-11 & F-13: Kitchen workflow transitions (RECUE -> EN_PREPARATION -> PRETE -> REMISE_AU_LIVREUR).
 */
@Stateless
public class PreparationServiceBean {

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @Inject
    private EventPublisherBean eventPublisher;

    @Audited(action = "TRANSITION_ORDER_STATUS", entity = "Order")
    public Order transition(Long orderId, OrderStatus nextStatus, Integer estimatedPrepMinutes) {
        Order order = em.find(Order.class, orderId);
        if (order == null) throw new IllegalArgumentException("Commande introuvable: " + orderId);
        order.setStatus(nextStatus);
        if (estimatedPrepMinutes != null && estimatedPrepMinutes > 0) {
            order.setEstimatedPrepMinutes(estimatedPrepMinutes);
        }
        eventPublisher.publishEvent("ORDER_STATUS_" + nextStatus.name(), String.valueOf(orderId),
                order.getClientEmail(), null,
                Map.of("orderNumber", order.getOrderNumber(), "status", nextStatus.name()));
        return order;
    }
}
