package ma.ensam.foodexpress.support.rules;

import ma.ensam.foodexpress.contracts.dto.ClaimMessageDto;
import ma.ensam.foodexpress.contracts.enums.ClaimCategory;
import ma.ensam.foodexpress.support.repo.ClaimRepository;
import ma.ensam.foodexpress.support.service.SupportClaimService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.jms.core.JmsTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RM-05: 3 hygiene complaints in 7 days suspends restaurant via JMS event,
 * and orders > 20 minutes late trigger an immediate support alert.
 */
class RM05Test {

    @Test
    void threeHygieneComplaintsInSevenDaysSuspendsRestaurant() {
        ClaimRepository repo = Mockito.mock(ClaimRepository.class);
        JmsTemplate jms = Mockito.mock(JmsTemplate.class);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(repo.countByRestaurantIdAndCategoryAndCreatedAtAfter(eq(7L), eq(ClaimCategory.HYGIENE), any()))
                .thenReturn(3L);

        SupportClaimService service = new SupportClaimService(repo, jms);
        service.registerClaim(new ClaimMessageDto(null, 100L, 7L, "client@foodexpress.local",
                ClaimCategory.HYGIENE, "Probleme hygiene", BigDecimal.ZERO, "corr-1", Instant.now()));

        verify(jms, atLeastOnce()).convertAndSend(anyString(), contains("RESTAURANT_SUSPENDED_HYGIENE"));
    }

    @Test
    void lateOrderOverTwentyMinutesAlertsSupport() {
        ClaimRepository repo = Mockito.mock(ClaimRepository.class);
        JmsTemplate jms = Mockito.mock(JmsTemplate.class);
        SupportClaimService service = new SupportClaimService(repo, jms);

        Instant promised = Instant.now().minus(25, ChronoUnit.MINUTES);
        assertTrue(service.checkLateOrderAlert(50L, promised, Instant.now()));
        verify(jms).convertAndSend(anyString(), contains("SUPPORT_LATE_ORDER_ALERT"));
    }
}
