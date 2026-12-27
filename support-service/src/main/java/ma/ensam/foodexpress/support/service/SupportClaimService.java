package ma.ensam.foodexpress.support.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ma.ensam.foodexpress.contracts.constants.MessagingConstants;
import ma.ensam.foodexpress.contracts.dto.ClaimMessageDto;
import ma.ensam.foodexpress.contracts.enums.ClaimCategory;
import ma.ensam.foodexpress.contracts.enums.ClaimStatus;
import ma.ensam.foodexpress.contracts.events.DomainEvent;
import ma.ensam.foodexpress.support.domain.Claim;
import ma.ensam.foodexpress.support.repo.ClaimRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * F-19..F-21 & RM-05:
 * - Lifecycle: OUVERTE -> EN_TRAITEMENT -> REMBOURSEE | REJETEE -> CLOTUREE
 * - 3 hygiene complaints in 7 days triggers RESTAURANT_SUSPENDED_HYGIENE event
 * - Late order (> 20 min) triggers SUPPORT_LATE_ORDER_ALERT in < 1 minute
 */
@Service
public class SupportClaimService {
    private static final Logger LOG = LoggerFactory.getLogger(SupportClaimService.class);
    private static final BigDecimal SUPPORT_REFUND_CAP = new BigDecimal("500.00");
    private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    private final ClaimRepository claimRepo;
    private final JmsTemplate jmsTemplate;

    public SupportClaimService(ClaimRepository claimRepo, JmsTemplate jmsTemplate) {
        this.claimRepo = claimRepo;
        this.jmsTemplate = jmsTemplate;
    }

    @JmsListener(destination = MessagingConstants.QUEUE_RECLAMATIONS)
    @Transactional
    public void onClaimMessage(String json) {
        try {
            ClaimMessageDto dto = MAPPER.readValue(json, ClaimMessageDto.class);
            registerClaim(dto);
        } catch (Exception ex) {
            LOG.error("Failed to consume claim message", ex);
            throw new RuntimeException(ex);
        }
    }

    @Transactional
    public Claim registerClaim(ClaimMessageDto dto) {
        Claim c = new Claim();
        c.setClaimRef(dto.claimRef() != null ? dto.claimRef() : "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        c.setOrderId(dto.orderId());
        c.setRestaurantId(dto.restaurantId());
        c.setClientId(dto.clientId());
        c.setCategory(dto.category());
        c.setDescription(dto.description());
        c.setStatus(ClaimStatus.OUVERTE);
        c.setCreatedAt(dto.createdAt() != null ? dto.createdAt() : Instant.now());
        claimRepo.save(c);

        // RM-05: 3 hygiene complaints in 7 days -> suspend restaurant & alert support immediately
        if (c.getCategory() == ClaimCategory.HYGIENE) {
            Instant sevenDaysAgo = Instant.now().minus(Duration.ofDays(7));
            long hygieneCount = claimRepo.countByRestaurantIdAndCategoryAndCreatedAtAfter(
                    c.getRestaurantId(), ClaimCategory.HYGIENE, sevenDaysAgo);
            if (hygieneCount >= 3) {
                emitEvent("RESTAURANT_SUSPENDED_HYGIENE", String.valueOf(c.getRestaurantId()),
                        "support@foodexpress.local",
                        Map.of("restaurantId", c.getRestaurantId(), "hygieneComplaints7d", hygieneCount));
                LOG.warn("RM-05: Restaurant {} hit {} hygiene complaints in 7 days -> suspended!", c.getRestaurantId(), hygieneCount);
            }
        }
        return c;
    }

    @Transactional
    public Claim transition(Long claimId, ClaimStatus target, BigDecimal refundAmount) {
        Claim c = claimRepo.findById(claimId).orElseThrow(() -> new IllegalArgumentException("Reclamation introuvable"));
        if (target == ClaimStatus.REMBOURSEE) {
            if (refundAmount == null || refundAmount.compareTo(SUPPORT_REFUND_CAP) > 0) {
                throw new IllegalArgumentException("Plafond de remboursement SUPPORT depasse (" + SUPPORT_REFUND_CAP + " MAD)");
            }
            c.setRefundAmount(refundAmount);
        }
        c.setStatus(target);
        claimRepo.save(c);
        emitEvent("CLAIM_STATUS_" + target.name(), String.valueOf(c.getId()), c.getClientId(),
                Map.of("claimRef", c.getClaimRef(), "status", target.name()));
        return c;
    }

    public boolean checkLateOrderAlert(Long orderId, Instant promisedAt, Instant now) {
        if (Duration.between(promisedAt, now).toMinutes() > 20) {
            emitEvent("SUPPORT_LATE_ORDER_ALERT", String.valueOf(orderId), "support@foodexpress.local",
                    Map.of("orderId", orderId, "delayMinutes", Duration.between(promisedAt, now).toMinutes()));
            return true;
        }
        return false;
    }

    private void emitEvent(String type, String aggregateId, String targetUser, Map<String, Object> payload) {
        try {
            DomainEvent evt = new DomainEvent(UUID.randomUUID().toString(), type, "support-service",
                    aggregateId, targetUser, UUID.randomUUID().toString(), Instant.now(), payload);
            jmsTemplate.convertAndSend(MessagingConstants.TOPIC_EVENEMENTS, MAPPER.writeValueAsString(evt));
        } catch (Exception ex) {
            LOG.warn("Could not publish support event {}: {}", type, ex.getMessage());
        }
    }
}
