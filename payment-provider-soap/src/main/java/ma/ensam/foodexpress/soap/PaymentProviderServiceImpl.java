package ma.ensam.foodexpress.soap;

import jakarta.jws.WebService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simulated external card payment provider exposed over JAX-WS SOAP (RM-03).
 * Cards ending with "0000" are deterministically declined for testability.
 * Amounts > 10000 MAD are declined as limit exceeded.
 */
@WebService(
        serviceName = "PaymentProviderService",
        portName = "PaymentProviderPort",
        endpointInterface = "ma.ensam.foodexpress.soap.PaymentProviderPort",
        targetNamespace = "http://payment.foodexpress.ensam.ma/"
)
public class PaymentProviderServiceImpl implements PaymentProviderPort {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentProviderServiceImpl.class);
    private static final BigDecimal MAX_SINGLE_CHARGE = new BigDecimal("10000.00");

    private final Map<String, AuthorizationResponse> idempotencyStore = new ConcurrentHashMap<>();
    private final AtomicBoolean simulatedOutage = new AtomicBoolean(false);

    @Override
    public AuthorizationResponse authorizePayment(AuthorizationRequest request) {
        if (simulatedOutage.get()) {
            throw new IllegalStateException("SERVICE_UNAVAILABLE: Prestataire de paiement temporairement indisponible");
        }
        if (request == null || request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return new AuthorizationResponse(false, null, "INVALID_AMOUNT", "Montant invalide");
        }
        if (request.getIdempotencyKey() != null && idempotencyStore.containsKey(request.getIdempotencyKey())) {
            LOG.info("Idempotent SOAP replay for key={}", request.getIdempotencyKey());
            return idempotencyStore.get(request.getIdempotencyKey());
        }

        AuthorizationResponse response;
        if ("0000".equals(request.getCardLast4())) {
            response = new AuthorizationResponse(false, null, "CARD_DECLINED", "Carte refusee par la banque emettrice");
        } else if (request.getAmount().compareTo(MAX_SINGLE_CHARGE) > 0) {
            response = new AuthorizationResponse(false, null, "LIMIT_EXCEEDED", "Plafond de paiement depasse (10000 MAD)");
        } else {
            String ref = "PSP-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
            response = new AuthorizationResponse(true, ref, "APPROVED", "Paiement autorise avec succes");
        }

        if (request.getIdempotencyKey() != null) {
            idempotencyStore.put(request.getIdempotencyKey(), response);
        }
        LOG.info("SOAP authorize orderId={} amount={} approved={} code={}",
                request.getOrderId(), request.getAmount(), response.isApproved(), response.getStatusCode());
        return response;
    }

    @Override
    public AuthorizationResponse refundPayment(String providerReference, BigDecimal amount, String reason) {
        if (simulatedOutage.get()) {
            throw new IllegalStateException("SERVICE_UNAVAILABLE");
        }
        if (providerReference == null || providerReference.isBlank() || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new AuthorizationResponse(false, null, "INVALID_REFUND", "Parametres de remboursement invalides");
        }
        String refundRef = "REF-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        LOG.info("SOAP refund origRef={} amount={} reason={} refundRef={}", providerReference, amount, reason, refundRef);
        return new AuthorizationResponse(true, refundRef, "REFUNDED", "Remboursement traite");
    }

    @Override
    public String ping() {
        return simulatedOutage.get() ? "DOWN" : "UP";
    }

    public void setSimulatedOutage(boolean outage) {
        this.simulatedOutage.set(outage);
    }
}
