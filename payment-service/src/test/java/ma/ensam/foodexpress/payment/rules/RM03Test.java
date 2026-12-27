package ma.ensam.foodexpress.payment.rules;

import ma.ensam.foodexpress.contracts.dto.PaymentRequestDto;
import ma.ensam.foodexpress.contracts.enums.PaymentMethod;
import ma.ensam.foodexpress.contracts.enums.PaymentStatus;
import ma.ensam.foodexpress.contracts.enums.RestaurantPlan;
import ma.ensam.foodexpress.payment.repo.PaymentRepository;
import ma.ensam.foodexpress.payment.service.CommissionCalculator;
import ma.ensam.foodexpress.payment.service.PaymentProcessingService;
import ma.ensam.foodexpress.payment.service.SoapPaymentClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * RM-03: Commission depends on plan & payment method, enforces monthly cap,
 * and falls back to EN_ATTENTE_AUTORISATION when SOAP provider is down.
 */
class RM03Test {

    @Test
    void commissionRespectsPlanRateAndMonthlyCap() {
        CommissionCalculator calc = new CommissionCalculator();
        // ESSENTIEL (18%) + CARTE (+2%) = 20%
        BigDecimal comm = calc.calculateCappedCommission(
                new BigDecimal("100.00"), RestaurantPlan.ESSENTIEL, PaymentMethod.CARTE, BigDecimal.ZERO);
        assertEquals(new BigDecimal("20.00"), comm);

        // Near cap 1500 MAD: only 10 MAD remaining
        BigDecimal capped = calc.calculateCappedCommission(
                new BigDecimal("500.00"), RestaurantPlan.ESSENTIEL, PaymentMethod.CARTE, new BigDecimal("1490.00"));
        assertEquals(new BigDecimal("10.00"), capped);
    }

    @Test
    void soapOutageQueuesPaymentAsPendingAuthorization() {
        PaymentRepository repo = Mockito.mock(PaymentRepository.class);
        when(repo.sumMonthlyCommission(anyLong(), anyString())).thenReturn(BigDecimal.ZERO);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        SoapPaymentClient soap = Mockito.mock(SoapPaymentClient.class);

        PaymentProcessingService service = new PaymentProcessingService(repo, new CommissionCalculator(), soap);
        var req = new PaymentRequestDto(99L, 1L, RestaurantPlan.PRO, "client@foodexpress.local",
                5L, new BigDecimal("100.00"), new BigDecimal("15.00"), new BigDecimal("115.00"),
                PaymentMethod.CARTE, "4242", "tok");

        var resp = service.enqueuePendingAuthorization(req, new RuntimeException("SOAP DOWN"));
        assertEquals(PaymentStatus.EN_ATTENTE_AUTORISATION, resp.status());
    }
}
