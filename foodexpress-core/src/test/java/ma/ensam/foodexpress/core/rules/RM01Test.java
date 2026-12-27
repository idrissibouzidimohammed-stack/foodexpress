package ma.ensam.foodexpress.core.rules;

import ma.ensam.foodexpress.core.domain.PreparationSlot;
import ma.ensam.foodexpress.core.domain.SlotWaitlistEntry;
import ma.ensam.foodexpress.core.ejb.EventPublisherBean;
import ma.ensam.foodexpress.core.ejb.OrderExpirationSchedulerBean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

/**
 * RM-01: Freed preparation slot is offered to the first waiting client for 10 minutes.
 */
@ExtendWith(MockitoExtension.class)
class RM01Test {

    @Mock
    private EventPublisherBean eventPublisher;

    @InjectMocks
    private OrderExpirationSchedulerBean scheduler;

    @Test
    void freedSlotIsOfferedToFirstWaitlistClientForTenMinutes() {
        PreparationSlot slot = new PreparationSlot();
        slot.setMaxCapacity(1);
        slot.setReservedCount(0);

        SlotWaitlistEntry first = new SlotWaitlistEntry();
        first.setSlot(slot);
        first.setClientEmail("first@foodexpress.local");
        first.setStatus("WAITING");

        SlotWaitlistEntry second = new SlotWaitlistEntry();
        second.setSlot(slot);
        second.setClientEmail("second@foodexpress.local");
        second.setStatus("WAITING");

        slot.getWaitlist().add(first);
        slot.getWaitlist().add(second);

        Instant now = Instant.now();
        scheduler.offerSlotToNextInWaitlist(slot, now);

        assertEquals("OFFERED", first.getStatus());
        assertEquals(now.plus(Duration.ofMinutes(10)), first.getOfferExpiresAt());
        assertEquals("WAITING", second.getStatus());
        verify(eventPublisher).publishEvent(eq("WAITLIST_SLOT_OFFERED"), anyString(),
                eq("first@foodexpress.local"), isNull(), anyMap());
    }
}
