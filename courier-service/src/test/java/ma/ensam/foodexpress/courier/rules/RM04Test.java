package ma.ensam.foodexpress.courier.rules;

import ma.ensam.foodexpress.contracts.enums.DeliveryStatus;
import ma.ensam.foodexpress.courier.domain.Courier;
import ma.ensam.foodexpress.courier.domain.Delivery;
import ma.ensam.foodexpress.courier.repo.CourierRepository;
import ma.ensam.foodexpress.courier.repo.DeliveryRepository;
import ma.ensam.foodexpress.courier.service.CourierDispatchService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * RM-04: Zone tension alert when pending > 2 * available couriers,
 * and courier can never carry more than 2 orders concurrently.
 */
class RM04Test {

    @Test
    void detectsZoneTensionWhenPendingExceedsTwiceAvailableCouriers() {
        CourierRepository courierRepo = Mockito.mock(CourierRepository.class);
        DeliveryRepository deliveryRepo = Mockito.mock(DeliveryRepository.class);
        when(courierRepo.countByZoneCodeAndAvailableTrue("Z-CENTRE")).thenReturn(3L);
        when(deliveryRepo.countByZoneCodeAndStatus("Z-CENTRE", DeliveryStatus.EN_ATTENTE_AFFECTATION)).thenReturn(7L);

        CourierDispatchService service = new CourierDispatchService(courierRepo, deliveryRepo);
        assertTrue(service.isZoneUnderTension("Z-CENTRE"));
    }

    @Test
    void courierCannotCarryMoreThanTwoOrdersSimultaneously() {
        CourierRepository courierRepo = Mockito.mock(CourierRepository.class);
        DeliveryRepository deliveryRepo = Mockito.mock(DeliveryRepository.class);

        Delivery d = new Delivery();
        d.setStatus(DeliveryStatus.EN_ATTENTE_AFFECTATION);
        d.setZoneCode("Z-CENTRE");

        Courier c = new Courier();
        c.setId(1L);
        c.setAvailable(true);
        c.setActiveOrdersCount(2);

        when(deliveryRepo.findById(10L)).thenReturn(Optional.of(d));
        when(courierRepo.findById(1L)).thenReturn(Optional.of(c));

        CourierDispatchService service = new CourierDispatchService(courierRepo, deliveryRepo);
        assertThrows(IllegalStateException.class, () -> service.assignDelivery(10L, 1L));
    }
}
