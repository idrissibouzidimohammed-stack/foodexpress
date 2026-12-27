package ma.ensam.foodexpress.courier.web;

import ma.ensam.foodexpress.contracts.dto.DeliveryAssignmentDto;
import ma.ensam.foodexpress.courier.domain.Courier;
import ma.ensam.foodexpress.courier.service.CourierDispatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class CourierController {
    private final CourierDispatchService service;

    public CourierController(CourierDispatchService service) {
        this.service = service;
    }

    @GetMapping("/couriers/available")
    public List<Courier> available(@RequestParam String zone) {
        return service.availableInZone(zone);
    }

    @GetMapping("/deliveries/zones/{zone}/tension")
    public Map<String, Object> zoneTension(@PathVariable String zone) {
        return Map.of("zone", zone, "tensionAlert", service.isZoneUnderTension(zone));
    }

    @PostMapping("/deliveries")
    public ResponseEntity<DeliveryAssignmentDto> create(@RequestParam Long orderId,
                                                        @RequestParam String zone,
                                                        @RequestParam(required = false) BigDecimal baseFee) {
        return ResponseEntity.status(201).body(service.createPendingDelivery(orderId, zone, baseFee));
    }

    @PostMapping("/deliveries/{deliveryId}/assign/{courierId}")
    public DeliveryAssignmentDto assign(@PathVariable Long deliveryId, @PathVariable Long courierId) {
        return service.assignDelivery(deliveryId, courierId);
    }
}
