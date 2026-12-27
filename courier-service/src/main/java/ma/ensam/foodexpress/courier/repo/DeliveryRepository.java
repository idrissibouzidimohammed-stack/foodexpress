package ma.ensam.foodexpress.courier.repo;

import ma.ensam.foodexpress.contracts.enums.DeliveryStatus;
import ma.ensam.foodexpress.courier.domain.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderId(Long orderId);
    long countByZoneCodeAndStatus(String zoneCode, DeliveryStatus status);
}
