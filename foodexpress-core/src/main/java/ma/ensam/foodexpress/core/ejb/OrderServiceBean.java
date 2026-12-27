package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.contracts.enums.OrderStatus;
import ma.ensam.foodexpress.core.domain.*;
import ma.ensam.foodexpress.core.dto.CreateOrderRequestDto;
import ma.ensam.foodexpress.core.dto.ForceSubstitutionRequestDto;
import ma.ensam.foodexpress.core.dto.OrderSummaryDto;
import ma.ensam.foodexpress.core.security.AccessPolicy;
import ma.ensam.foodexpress.core.security.Audited;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Core order business service implementing:
 * - F-06..F-10 (cart fees, slot capacity, waitlist, scheduled orders)
 * - RM-01 (15 min payment deadline, waitlist offer)
 * - RM-02 (allergen & out-of-stock block + forced substitution with justification)
 * - RM-06 (max 3 active orders/client, single-use promo code with @Version)
 * - RM-07 (optimistic lock on last dish portion)
 * - RM-08 (@Audited)
 */
@Stateless
public class OrderServiceBean {
    public static final int MAX_ACTIVE_ORDERS_PER_CLIENT = 3;
    public static final Duration PAYMENT_TIMEOUT = Duration.ofMinutes(15);
    public static final Duration WAITLIST_OFFER_WINDOW = Duration.ofMinutes(10);
    private static final BigDecimal SURGE_MULTIPLIER = new BigDecimal("1.50");

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @Inject
    private EventPublisherBean eventPublisher;

    @Audited(action = "CREATE_ORDER", entity = "Order")
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public OrderSummaryDto placeOrder(CreateOrderRequestDto req, String clientEmail, String actorRole) {
        Instant now = Instant.now();
        // RM-06: enforce max concurrent active orders per client
        long activeCount = em.createNamedQuery("Order.countActiveByClient", Long.class)
                .setParameter("email", clientEmail)
                .setParameter("activeStatuses", List.of(
                        OrderStatus.EN_ATTENTE_PAIEMENT, OrderStatus.VALIDEE,
                        OrderStatus.RECUE, OrderStatus.EN_PREPARATION, OrderStatus.PRETE,
                        OrderStatus.EN_LIVRAISON))
                .getSingleResult();
        if (activeCount >= MAX_ACTIVE_ORDERS_PER_CLIENT) {
            throw new IllegalStateException("RM-06: Un client ne peut pas avoir plus de "
                    + MAX_ACTIVE_ORDERS_PER_CLIENT + " commandes en cours.");
        }

        Restaurant restaurant = em.find(Restaurant.class, req.restaurantId());
        if (restaurant == null || restaurant.isSuspended()) {
            throw new IllegalStateException("Restaurant introuvable ou temporairement suspendu.");
        }

        UserAccount client = findClientByEmail(clientEmail);
        if (client != null && client.getPaymentRestrictedUntil() != null
                && now.isBefore(client.getPaymentRestrictedUntil())) {
            throw new IllegalStateException("RM-06: Paiement restreint jusqu'au " + client.getPaymentRestrictedUntil());
        }

        Set<String> clientAllergens = extractAllergenCodes(client);
        List<String> blockReasons = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        Order order = new Order();
        order.setOrderNumber("FX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setClientEmail(clientEmail);
        order.setRestaurant(restaurant);
        order.setPaymentMethod(req.paymentMethod());
        order.setScheduledFor(req.scheduledFor());
        order.setDeliveryAddress(new Address(
                req.street() != null ? req.street() : "Adresse par defaut",
                req.city() != null ? req.city() : restaurant.getAddress().getCity(),
                "50000", 33.8935, -5.5473));

        for (CreateOrderRequestDto.OrderLineDto line : req.lines()) {
            Article article = em.find(Article.class, line.articleId());
            if (article == null) {
                throw new IllegalArgumentException("Article introuvable: " + line.articleId());
            }
            if (article instanceof Plat plat) {
                // RM-02 & RM-07: stock + allergen check with optimistic lock on @Version
                if (!plat.isInStock(line.quantity())) {
                    blockReasons.add("Plat en rupture ou stock insuffisant: " + plat.getName());
                } else if (plat.getRemainingStock() != null) {
                    plat.setRemainingStock(plat.getRemainingStock() - line.quantity());
                }
                for (Allergen a : plat.getAllergens()) {
                    if (clientAllergens.contains(a.getCode())) {
                        blockReasons.add("Allergene detecte (" + a.getCode() + ") dans " + plat.getName());
                    }
                }
            }
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setArticle(article);
            item.setQuantity(line.quantity());
            item.setUnitPrice(article.getPrice());
            item.setSpecialNote(line.note());
            order.getItems().add(item);
            subtotal = subtotal.add(article.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }

        // Delivery fee with optional surge (F-06 / RM-04)
        BigDecimal fee = restaurant.getZone().getBaseFee();
        if (restaurant.getZone().isSurgeActive()) {
            fee = fee.multiply(SURGE_MULTIPLIER).setScale(2, RoundingMode.HALF_UP);
        }

        // RM-06: Single-use promo code protected by @Version
        BigDecimal discount = BigDecimal.ZERO;
        if (req.promoCode() != null && !req.promoCode().isBlank()) {
            PromoCode promo = findPromo(req.promoCode().trim().toUpperCase());
            if (promo == null || !promo.isRedeemable(subtotal, now)) {
                throw new IllegalStateException("RM-06: Code promo invalide, expire ou deja utilise.");
            }
            promo.setUsedCount(promo.getUsedCount() + 1);
            discount = promo.getDiscountAmount();
            order.setPromoCodeApplied(promo.getCode());
        }

        // Slot reservation (F-08, F-09, RM-01)
        if (req.slotId() != null) {
            PreparationSlot slot = em.find(PreparationSlot.class, req.slotId());
            if (slot != null) {
                if (!slot.hasCapacity()) {
                    SlotWaitlistEntry entry = new SlotWaitlistEntry();
                    entry.setSlot(slot);
                    entry.setClientEmail(clientEmail);
                    em.persist(entry);
                    throw new IllegalStateException("F-09: Creneau complet. Vous avez ete ajoute a la liste d'attente.");
                }
                slot.setReservedCount(slot.getReservedCount() + 1);
                order.setPreparationSlot(slot);
            }
        }

        order.setSubtotal(subtotal);
        order.setDeliveryFee(fee);
        order.setDiscountAmount(discount);
        order.setTotalAmount(subtotal.add(fee).subtract(discount).max(BigDecimal.ZERO));
        order.setPromisedAt(now.plus(Duration.ofMinutes(restaurant.getAvgPrepMinutes() + 20)));

        if (!blockReasons.isEmpty()) {
            order.setStatus(OrderStatus.BLOQUEE_ALLERGENE);
            order.setAllergenBlockReason(String.join("; ", blockReasons));
        } else {
            order.setStatus(OrderStatus.EN_ATTENTE_PAIEMENT);
            order.setPaymentDeadline(now.plus(PAYMENT_TIMEOUT));
        }

        try {
            em.persist(order);
            em.flush();
        } catch (OptimisticLockException ex) {
            throw new IllegalStateException("RM-07: Conflit concurrent detecte (derniere portion ou code promo). Veuillez reessayer.", ex);
        }

        eventPublisher.publishEvent(
                order.getStatus() == OrderStatus.BLOQUEE_ALLERGENE ? "ORDER_BLOCKED_RM02" : "ORDER_CREATED",
                String.valueOf(order.getId()),
                clientEmail,
                null,
                Map.of("orderNumber", order.getOrderNumber(), "status", order.getStatus().name(),
                        "total", order.getTotalAmount())
        );
        return toDto(order, actorRole);
    }

    /**
     * RM-02: Restaurateur forces substitution with mandatory justification (>= 10 chars).
     */
    @Audited(action = "FORCE_SUBSTITUTION", entity = "Order")
    public OrderSummaryDto forceSubstitution(ForceSubstitutionRequestDto req, String actorRole) {
        Order order = em.find(Order.class, req.orderId());
        if (order == null || order.getStatus() != OrderStatus.BLOQUEE_ALLERGENE) {
            throw new IllegalStateException("Commande introuvable ou non bloquee pour allergene/rupture.");
        }
        if (req.justification() == null || req.justification().trim().length() < 10) {
            throw new IllegalArgumentException("RM-02: Justification obligatoire (>= 10 caracteres).");
        }
        order.setSubstitutionJustification(req.justification().trim());
        order.setStatus(OrderStatus.EN_ATTENTE_SUBSTITUTION);
        eventPublisher.publishEvent("ORDER_SUBSTITUTION_PROPOSED", String.valueOf(order.getId()),
                order.getClientEmail(), null,
                Map.of("orderNumber", order.getOrderNumber(), "justification", order.getSubstitutionJustification()));
        return toDto(order, actorRole);
    }

    @Audited(action = "ACCEPT_SUBSTITUTION", entity = "Order")
    public OrderSummaryDto acceptSubstitution(Long orderId, String clientEmail, String actorRole) {
        Order order = em.find(Order.class, orderId);
        if (order == null || !order.getClientEmail().equalsIgnoreCase(clientEmail)) {
            throw new SecurityException("S-07: Acces refuse a la commande " + orderId);
        }
        order.setSubstitutionAcceptedByClient(true);
        order.setStatus(OrderStatus.EN_ATTENTE_PAIEMENT);
        order.setPaymentDeadline(Instant.now().plus(PAYMENT_TIMEOUT));
        return toDto(order, actorRole);
    }

    /**
     * S-08: Role-aware DTO mapping (COMPTABLE/LIVREUR never receive client street/phone).
     */
    public OrderSummaryDto toDto(Order o, String actorRole) {
        boolean showContact = AccessPolicy.canViewClientContactInfo(actorRole);
        String street = showContact && o.getDeliveryAddress() != null ? o.getDeliveryAddress().getStreet() : null;
        return new OrderSummaryDto(
                o.getId(), o.getOrderNumber(),
                o.getRestaurant().getId(), o.getRestaurant().getName(),
                o.getClientEmail(),
                street,
                null, // masked unless explicit contact read (RM-08)
                o.getStatus(),
                o.getSubtotal(), o.getDeliveryFee(), o.getDiscountAmount(), o.getTotalAmount(),
                o.isPaid(),
                o.getAllergenBlockReason(), o.getSubstitutionJustification(),
                o.getPaymentDeadline(), o.getPromisedAt(), o.getCreatedAt()
        );
    }

    private UserAccount findClientByEmail(String email) {
        List<UserAccount> res = em.createNamedQuery("UserAccount.findByEmail", UserAccount.class)
                .setParameter("email", email).getResultList();
        return res.isEmpty() ? null : res.get(0);
    }

    private PromoCode findPromo(String code) {
        List<PromoCode> res = em.createQuery("SELECT p FROM PromoCode p WHERE p.code = :code", PromoCode.class)
                .setParameter("code", code).getResultList();
        return res.isEmpty() ? null : res.get(0);
    }

    private Set<String> extractAllergenCodes(UserAccount user) {
        if (user == null || user.getDeclaredAllergens() == null) return Set.of();
        Set<String> codes = new HashSet<>();
        for (Allergen a : user.getDeclaredAllergens()) codes.add(a.getCode());
        return codes;
    }
}
