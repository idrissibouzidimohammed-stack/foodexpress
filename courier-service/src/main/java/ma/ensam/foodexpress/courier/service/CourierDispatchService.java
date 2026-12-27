package ma.ensam.foodexpress.courier.service;

import ma.ensam.foodexpress.contracts.dto.DeliveryAssignmentDto;
import ma.ensam.foodexpress.contracts.enums.DeliveryStatus;
import ma.ensam.foodexpress.courier.domain.Courier;
import ma.ensam.foodexpress.courier.domain.Delivery;
import ma.ensam.foodexpress.courier.repo.CourierRepository;
import ma.ensam.foodexpress.courier.repo.DeliveryRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * F-16 / F-17 / RM-04 / RM-07:
 * - Courier cannot carry more than 2 orders simultaneously (RM-04).
 * - Zone tension detected when pending orders > 2 * available couriers (RM-04).
 * - Optimistic locking (@Version) prevents two dispatchers assigning the same delivery (RM-07).
 */
@Service
public class CourierDispatchService {
    public static final BigDecimal SURGE_MULTIPLIER = new BigDecimal("1.50");

    private final CourierRepository courierRepo;
    private final DeliveryRepository deliveryRepo;

    public CourierDispatchService(CourierRepository courierRepo, DeliveryRepository deliveryRepo) {
        this.courierRepo = courierRepo;
        this.deliveryRepo = deliveryRepo;
    }

    public boolean isZoneUnderTension(String zoneCode) {
        long pending = deliveryRepo.countByZoneCodeAndStatus(zoneCode, DeliveryStatus.EN_ATTENTE_AFFECTATION);
        long available = courierRepo.countByZoneCodeAndAvailableTrue(zoneCode);
        return pending > (2L * available);
    }

    @Transactional
    public DeliveryAssignmentDto assignDelivery(Long deliveryId, Long courierId) {
        Delivery delivery = deliveryRepo.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("Course introuvable: " + deliveryId));
        if (delivery.getStatus() != DeliveryStatus.EN_ATTENTE_AFFECTATION) {
            throw new IllegalStateException("RM-07: Cette course est deja affectee.");
        }
        Courier courier = courierRepo.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Livreur introuvable: " + courierId));
        if (!courier.canAcceptOrder()) {
            throw new IllegalStateException("RM-04: Un livreur ne peut jamais porter plus de 2 commandes en meme temps.");
        }

        boolean surge = isZoneUnderTension(delivery.getZoneCode());
        BigDecimal multiplier = surge ? SURGE_MULTIPLIER : BigDecimal.ONE;

        courier.setActiveOrdersCount(courier.getActiveOrdersCount() + 1);
        delivery.setCourierId(courier.getId());
        delivery.setStatus(DeliveryStatus.AFFECTEE);
        delivery.setSurgeMultiplier(multiplier);
        delivery.setFeeAmount(delivery.getFeeAmount().multiply(multiplier));
        delivery.setAssignedAt(Instant.now());

        try {
            courierRepo.saveAndFlush(courier);
            deliveryRepo.saveAndFlush(delivery);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new IllegalStateException("RM-07: Conflit concurrent - la course a deja ete affectee par un autre dispatcher.", ex);
        }
        return toDto(delivery, courier);
    }

    @Transactional
    public DeliveryAssignmentDto createPendingDelivery(Long orderId, String zoneCode, BigDecimal baseFee) {
        Delivery d = new Delivery();
        d.setOrderId(orderId);
        d.setZoneCode(zoneCode);
        d.setFeeAmount(baseFee != null ? baseFee : new BigDecimal("15.00"));
        d.setStatus(DeliveryStatus.EN_ATTENTE_AFFECTATION);
        if (isZoneUnderTension(zoneCode)) {
            d.setSurgeMultiplier(SURGE_MULTIPLIER);
        }
        deliveryRepo.save(d);
        return toDto(d, null);
    }

    public List<Courier> availableInZone(String zoneCode) {
        return courierRepo.findByZoneCodeAndAvailableTrueOrderByActiveOrdersCountAsc(zoneCode);
    }

    private DeliveryAssignmentDto toDto(Delivery d, Courier c) {
        return new DeliveryAssignmentDto(d.getId(), d.getOrderId(), d.getCourierId(), d.getZoneCode(),
                d.getStatus(), d.getFeeAmount(), d.getSurgeMultiplier(),
                c != null ? c.getLatitude() : 33.8935, c != null ? c.getLongitude() : -5.5473,
                d.getAssignedAt(), d.getPromisedAt());
    }
}
