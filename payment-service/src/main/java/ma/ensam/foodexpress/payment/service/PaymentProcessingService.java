package ma.ensam.foodexpress.payment.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import ma.ensam.foodexpress.contracts.dto.PaymentRequestDto;
import ma.ensam.foodexpress.contracts.dto.PaymentResponseDto;
import ma.ensam.foodexpress.contracts.enums.PaymentMethod;
import ma.ensam.foodexpress.contracts.enums.PaymentStatus;
import ma.ensam.foodexpress.payment.domain.Payment;
import ma.ensam.foodexpress.payment.repo.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

/**
 * F-22..F-24 & RM-03:
 * - Automatic split: restaurant share, courier share, capped commission
 * - Card authorization via SOAP with Resilience4j circuit breaker & retry
 * - If SOAP is unavailable -> EN_ATTENTE_AUTORISATION and retried by scheduler
 */
@Service
public class PaymentProcessingService {
    private static final Logger LOG = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final PaymentRepository repo;
    private final CommissionCalculator calculator;
    private final SoapPaymentClient soapClient;

    public PaymentProcessingService(PaymentRepository repo, CommissionCalculator calculator, SoapPaymentClient soapClient) {
        this.repo = repo;
        this.calculator = calculator;
        this.soapClient = soapClient;
    }

    @Transactional
    @CircuitBreaker(name = "soapPayment", fallbackMethod = "enqueuePendingAuthorization")
    @Retry(name = "soapPayment")
    public PaymentResponseDto processPayment(PaymentRequestDto req) {
        BigDecimal accrued = repo.sumMonthlyCommission(req.restaurantId(), YearMonth.now().toString());
        BigDecimal commission = calculator.calculateCappedCommission(
                req.subtotalAmount(), req.restaurantPlan(), req.method(), accrued);
        BigDecimal courierShare = req.deliveryFee();
        BigDecimal restaurantShare = req.subtotalAmount().subtract(commission).max(BigDecimal.ZERO);

        Payment p = new Payment();
        p.setOrderId(req.orderId());
        p.setRestaurantId(req.restaurantId());
        p.setRestaurantPlan(req.restaurantPlan());
        p.setClientId(req.clientId());
        p.setMethod(req.method());
        p.setTotalAmount(req.totalAmount());
        p.setCommissionAmount(commission);
        p.setRestaurantShare(restaurantShare);
        p.setCourierShare(courierShare);
        p.setCardLast4(req.cardLast4());

        if (req.method() == PaymentMethod.CARTE) {
            var res = soapClient.authorize(req.orderId(), req.cardToken(), req.cardLast4(),
                    req.totalAmount(), "ORDER-" + req.orderId());
            if (res.approved()) {
                p.setStatus(PaymentStatus.AUTORISE);
                p.setProviderReference(res.reference());
            } else {
                p.setStatus(PaymentStatus.REFUSE);
            }
        } else {
            p.setStatus(PaymentStatus.CAPTURE);
            p.setProviderReference(req.method().name() + "-" + req.orderId());
        }

        repo.save(p);
        return toDto(p, "Paiement traite");
    }

    /** RM-03 fallback when SOAP payment provider is unavailable */
    @Transactional
    public PaymentResponseDto enqueuePendingAuthorization(PaymentRequestDto req, Throwable ex) {
        LOG.warn("RM-03 fallback triggered for orderId={}: {}", req.orderId(), ex.getMessage());
        BigDecimal accrued = repo.sumMonthlyCommission(req.restaurantId(), YearMonth.now().toString());
        BigDecimal commission = calculator.calculateCappedCommission(
                req.subtotalAmount(), req.restaurantPlan(), req.method(), accrued);

        Payment p = new Payment();
        p.setOrderId(req.orderId());
        p.setRestaurantId(req.restaurantId());
        p.setRestaurantPlan(req.restaurantPlan());
        p.setClientId(req.clientId());
        p.setMethod(req.method());
        p.setTotalAmount(req.totalAmount());
        p.setCommissionAmount(commission);
        p.setRestaurantShare(req.subtotalAmount().subtract(commission).max(BigDecimal.ZERO));
        p.setCourierShare(req.deliveryFee());
        p.setCardLast4(req.cardLast4());
        p.setStatus(PaymentStatus.EN_ATTENTE_AUTORISATION);
        repo.save(p);
        return toDto(p, "Prestataire SOAP indisponible - paiement mis EN_ATTENTE_AUTORISATION pour reprise");
    }

    /** RM-03 scheduler replaying pending card authorizations */
    @Scheduled(fixedDelay = 60000)
    @Transactional
    public int replayPendingAuthorizations() {
        List<Payment> pending = repo.findByStatus(PaymentStatus.EN_ATTENTE_AUTORISATION);
        int replayed = 0;
        for (Payment p : pending) {
            try {
                var res = soapClient.authorize(p.getOrderId(), "retry-token", p.getCardLast4(),
                        p.getTotalAmount(), "ORDER-" + p.getOrderId());
                p.setStatus(res.approved() ? PaymentStatus.AUTORISE : PaymentStatus.REFUSE);
                p.setProviderReference(res.reference());
                replayed++;
            } catch (Exception ex) {
                p.setRetryCount(p.getRetryCount() + 1);
                LOG.debug("RM-03 replay deferred for orderId={} attempt={}", p.getOrderId(), p.getRetryCount());
            }
            repo.save(p);
        }
        return replayed;
    }

    private PaymentResponseDto toDto(Payment p, String message) {
        return new PaymentResponseDto(p.getId(), p.getOrderId(), p.getStatus(), p.getTotalAmount(),
                p.getCommissionAmount(), p.getRestaurantShare(), p.getCourierShare(),
                p.getProviderReference(), message, Instant.now());
    }
}
